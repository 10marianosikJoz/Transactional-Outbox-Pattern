package com.marjoz;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import tools.jackson.databind.ObjectMapper;

@ComponentScan(basePackages = "com.marjoz")
@Configuration(proxyBeanMethods = false)
@EnableScheduling
class OrderModuleConfiguration {

    OrderFacade orderFacade() {
        return new OrderFacade(new OrderInMemoryRepository(),
                               new OutboxInMemoryRepository(),
                               new ObjectMapper());
    }

    @Bean
    OrderFacade orderFacade(final OrderRepository orderRepository,
                            final OutboxRepository outboxRepository) {

        return new OrderFacade(orderRepository,
                               outboxRepository,
                               new ObjectMapper());
    }

    @Bean
    OutboxPublisher outboxPublisher(final OutboxRepository outboxRepository,
                                    final KafkaTemplate<String, String> kafkaTemplate) {

        return new OutboxPublisher(outboxRepository, kafkaTemplate);
    }
}