package com.marjoz;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(classes = OutboxPatternIntegrationTest.TestConfig.class)
@Testcontainers
class OutboxPatternIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
    }

    @Configuration
    @Import({
            OrderModuleConfiguration.class,
            PaymentModuleConfiguration.class
    })
    @EnableJpaRepositories(basePackages = "com.marjoz")
    @EntityScan(basePackages = "com.marjoz")
    static class TestConfig {}

    @Autowired
    private OrderFacade orderFacade;

    @Autowired
    private OutboxRepository outboxRepository;

    @Autowired
    private OrderProjectionRepository orderProjectionRepository;

    @Autowired
    private ProcessedMessageRepository processedMessageRepository;

    @Autowired
    private OutboxPublisher outboxPublisher;

    @Test
    void shouldProcessCompleteOutboxFlowAndEnsureIdempotency() {
        // Creating new order
        var command = new CreateOrderCommand("1000", 50);
        orderFacade.createOrder(command);

        // Fetching the outbox event before publishing
        var outboxEvent = outboxRepository.findAll().getFirst();
        assertThat(outboxEvent.getStatus()).isEqualTo(OutboxEvent.OutboxStatus.NEW);

        // Publishing event
        outboxPublisher.publish();

        // Waiting until the outbox event status changes to SENT
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            var updated = outboxRepository.findById(outboxEvent.getId()).orElseThrow();
            assertThat(updated.getStatus()).isEqualTo(OutboxEvent.OutboxStatus.SENT);
        });

        // Waiting until the Kafka listener processes the event and stores it in ProcessedMessage
        await().atMost(20, TimeUnit.SECONDS).untilAsserted(() -> {
            var processedCount = processedMessageRepository.findAll().size();
            assertThat(processedCount).isGreaterThan(0);
        });

        // Remember the number of records before re-publishing the same event
        var initialProjectionNumber = orderProjectionRepository.findAll().size();
        var initialProcessedNumber = processedMessageRepository.findAll().size();

        // Re-publishing the same event (simulating a retry)
        outboxPublisher.publish();

        // Verify that the number of records remains unchanged (idempotency)
        await().pollDelay(2, TimeUnit.SECONDS).atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            assertThat(orderProjectionRepository.findAll().size()).isEqualTo(initialProjectionNumber);
            assertThat(processedMessageRepository.findAll().size()).isEqualTo(initialProcessedNumber);
        });
    }
}