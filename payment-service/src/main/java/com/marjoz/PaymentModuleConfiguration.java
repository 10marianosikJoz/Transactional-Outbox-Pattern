package com.marjoz;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

@ComponentScan(basePackages = "com.marjoz")
@Configuration(proxyBeanMethods = false)
class PaymentModuleConfiguration {

    PaymentFacade paymentFacade() {
        return new PaymentFacade(new ProcessedMessageInMemoryRepository(),
                                 new OrderProjectionInMemoryRepository(),
                                 new ObjectMapper());
    }

    @Bean
    PaymentFacade paymentFacade(final ProcessedMessageRepository processedMessageRepository,
                                final OrderProjectionRepository orderProjectionRepository) {

        return new PaymentFacade(processedMessageRepository,
                                 orderProjectionRepository,
                                 new ObjectMapper());
    }
}