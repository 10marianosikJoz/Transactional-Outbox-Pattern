package com.marjoz;

import com.marjoz.OutboxEvent.OutboxStatus;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publish() {

        var events = outboxRepository.findEventsToProcess();

        for (var event : events) {

            event.setStatus(OutboxStatus.PROCESSING);
            event.setUpdatedAt(LocalDateTime.now());
            outboxRepository.save(event);


            var record = new ProducerRecord<>("order-events-topic",
                                              event.getAggregateId(),
                                              event.getPayload());

            record.headers().add("event-id", event.getId().toString().getBytes(StandardCharsets.UTF_8));

            kafkaTemplate.send(record)
                    .thenAccept(result -> markSent(event))
                    .exceptionally(ex -> {
                        markFailed(event);
                        return null;
                    });
        }
    }

    @Transactional
    protected void markSent(OutboxEvent event) {
        event.setStatus(OutboxStatus.SENT);
        event.setUpdatedAt(LocalDateTime.now());

        outboxRepository.save(event);
    }

    @Transactional
    protected void markFailed(OutboxEvent event) {
        event.setStatus(OutboxStatus.FAILED);
        event.setUpdatedAt(LocalDateTime.now());

        outboxRepository.save(event);
    }
}