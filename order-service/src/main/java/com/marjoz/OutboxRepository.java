package com.marjoz;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@AllArgsConstructor(access = AccessLevel.PACKAGE)
class OutboxSqlRepository implements OutboxRepository {

    private final OutboxJpaRepository outboxJpaRepository;

    @Override
    public void save(OutboxEvent outboxEvent) {
        outboxJpaRepository.save(outboxEvent);
    }

    @Override
    public List<OutboxEvent> findEventsToProcess() {
        return outboxJpaRepository.findEventsToProcess();
    }

    @Override
    public void deleteAll() {
        outboxJpaRepository.deleteAll();
    }

    @Override
    public List<OutboxEvent> findAll() {
        return outboxJpaRepository.findAll();
    }

    @Override
    public Optional<OutboxEvent> findById(UUID id) {
        return outboxJpaRepository.findById(id);
    }
}

interface OutboxRepository {

    void save(OutboxEvent outboxEvent);

    List<OutboxEvent> findEventsToProcess();

    void deleteAll();

    List<OutboxEvent> findAll();

    Optional<OutboxEvent> findById(UUID id);
}

interface OutboxJpaRepository extends JpaRepository<OutboxEvent, UUID>{

    @Query("SELECT e FROM OutboxEvent e WHERE e.status IN ('NEW', 'FAILED')")
    List<OutboxEvent> findEventsToProcess();
}