package com.marjoz;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

class ProcessedMessageInMemoryRepository implements ProcessedMessageRepository {

    private final Map<UUID, ProcessedMessage> DATABASE = new ConcurrentHashMap<>();

    @Override
    public boolean existsById(UUID orderId) {
        return DATABASE.values().stream()
                .anyMatch(it -> it.getMessageId().equals(orderId));
    }

    @Override
    public void save(ProcessedMessage processedMessage) {
        processedMessage.setMessageId(UUID.randomUUID());

        DATABASE.put(processedMessage.getMessageId(), processedMessage);
    }

    @Override
    public void deleteAll() {
        DATABASE.clear();
    }

    @Override
    public List<ProcessedMessage> findAll() {
        return new ArrayList<>(DATABASE.values());
    }
}