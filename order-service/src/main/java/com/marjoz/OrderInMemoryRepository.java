package com.marjoz;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

class OrderInMemoryRepository implements OrderRepository {

    private final Map<UUID, Order> DATABASE = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        order.setId(UUID.randomUUID());

        DATABASE.put(order.getId(), order);
        return order;
    }
}