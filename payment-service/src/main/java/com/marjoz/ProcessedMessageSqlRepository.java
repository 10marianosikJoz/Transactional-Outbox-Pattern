package com.marjoz;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@AllArgsConstructor(access = AccessLevel.PACKAGE)
class ProcessedMessageSqlRepository implements ProcessedMessageRepository {

    private final ProcessedMessageJpaRepository processedMessageJpaRepository;

    @Override
    public boolean existsById(UUID orderId) {
        return processedMessageJpaRepository.existsById(orderId);
    }

    @Override
    public void save(ProcessedMessage processedMessage) {
        processedMessageJpaRepository.save(processedMessage);
    }

    @Override
    public void deleteAll() {
        processedMessageJpaRepository.deleteAll();
    }

    @Override
    public List<ProcessedMessage> findAll() {
        return processedMessageJpaRepository.findAll();
    }
}

interface ProcessedMessageRepository {

    boolean existsById(UUID orderId);

    void save(ProcessedMessage processedMessage);

    void deleteAll();

    List<ProcessedMessage> findAll();
}

interface ProcessedMessageJpaRepository extends JpaRepository<ProcessedMessage, UUID> {}