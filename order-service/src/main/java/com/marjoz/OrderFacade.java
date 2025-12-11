package com.marjoz;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.marjoz.OutboxEvent.OutboxStatus.*;

@AllArgsConstructor(access = AccessLevel.PACKAGE)
class OrderFacade {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper mapper;

    @Transactional
    public Order createOrder(CreateOrderCommand createOrderCommand) {
        var order = Order.builder().productId(createOrderCommand.productId()).quantity(createOrderCommand.quantity()).build();
        var persistedOrder = orderRepository.save(order);

        var event = new OrderCreatedEvent(order.getId(),
                                          order.getProductId(),
                                          order.getQuantity());

        var outboxEvent = OutboxEvent.builder()
                .id(UUID.randomUUID())
                .aggregateId(order.getId().toString())
                .eventType("OrderCreated")
                .payload(write(event))
                .status(NEW)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();


        outboxRepository.save(outboxEvent);

        return persistedOrder;
    }

    private String write(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        }
        catch (Exception e) { throw new RuntimeException(e); }
    }
}
