package com.marjoz;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

class OutboxInMemoryRepository implements OutboxRepository {

    private final Map<UUID, OutboxEvent> DATABASE = new ConcurrentHashMap<>();

    @Override
    public void save(OutboxEvent outboxEvent) {
        DATABASE.put(outboxEvent.getId(), outboxEvent);
    }

    @Override
    public List<OutboxEvent> findEventsToProcess() {
        return DATABASE.values().stream()
                .filter(it -> it.getStatus().name().equals("NEW") || it.getStatus().name().equals("FAILED"))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAll() {
        DATABASE.clear();
    }

    @Override
    public List<OutboxEvent> findAll() {
        return new ArrayList<>(DATABASE.values());
    }

    @Override
    public Optional<OutboxEvent> findById(UUID id) {
        return Optional.ofNullable(DATABASE.get(id));
    }
}