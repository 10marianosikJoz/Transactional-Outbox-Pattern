package com.marjoz;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
class PaymentFacade {

    private final ProcessedMessageRepository processedMessageRepository;
    private final OrderProjectionRepository orderProjectionRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-events-topic", groupId = "order-service")
    public void onMessage(ConsumerRecord<String, String> record) {

        var eventId = UUID.fromString(new String(record.headers()
                                                       .lastHeader("event-id")
                                                       .value(), StandardCharsets.UTF_8));

        if (!markAsProcessedIfNotExists(eventId)) {
            return;
        }

        var event = parse(record.value());

        processEventIdempotently(event);
    }

    private OrderCreatedEvent parse(String json) {
        try {
            return objectMapper.readValue(json, OrderCreatedEvent.class);
        }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    @Transactional
    public boolean markAsProcessedIfNotExists(UUID eventId) {

        if (processedMessageRepository.existsById(eventId)) {
            return false;
        }

        processedMessageRepository.save(new ProcessedMessage(eventId, LocalDateTime.now()));

        return true;
    }

    @Transactional
    public void processEventIdempotently(OrderCreatedEvent event) {

        if (orderProjectionRepository.existsById(event.orderId())) {
            return;
        }

        var orderProjection = OrderProjection.builder()
                .orderId(event.orderId())
                .productId(event.productId())
                .quantity(event.quantity())
                .createdAt(LocalDateTime.now())
                .build();

        orderProjectionRepository.save(orderProjection);
    }
}