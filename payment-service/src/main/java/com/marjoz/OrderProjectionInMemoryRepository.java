package com.marjoz;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class OrderProjectionInMemoryRepository implements OrderProjectionRepository {

    private final Map<UUID, OrderProjection> DATABASE = new ConcurrentHashMap<>();

    @Override
    public boolean existsById(UUID orderId) {
        return DATABASE.values().stream()
                .anyMatch(it -> it.getOrderId().equals(orderId));
    }

    @Override
    public void save(OrderProjection orderProjection) {
        orderProjection.setOrderId(UUID.randomUUID());

        DATABASE.put(orderProjection.getOrderId(), orderProjection);
    }

    @Override
    public void deleteAll() {
        DATABASE.clear();
    }

    @Override
    public List<OrderProjection> findAll() {
        return new ArrayList<>(DATABASE.values());
    }

    @Override
    public Optional<OrderProjection> findById(UUID id) {
        return Optional.of(DATABASE.get(id));
    }
}
