package com.marjoz;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentFacadeTest {

    private final PaymentModuleConfiguration paymentModuleConfiguration = new PaymentModuleConfiguration();
    private final PaymentFacade paymentFacade = paymentModuleConfiguration.paymentFacade();

    @Test
    void shouldMarkAsProcessedIfNotExists() {

        //given
        //when
        var result = paymentFacade.markAsProcessedIfNotExists(UUID.randomUUID());

        //then
        assertThat(result).isEqualTo(true);
    }
}