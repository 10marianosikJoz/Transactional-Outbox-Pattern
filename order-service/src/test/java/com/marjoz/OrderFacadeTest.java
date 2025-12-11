package com.marjoz;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderFacadeTest {

    private final OrderModuleConfiguration orderModuleConfiguration = new OrderModuleConfiguration();
    private final OrderFacade orderFacade = orderModuleConfiguration.orderFacade();


    @Test
    void shouldCreateOrder() {

        //given
        var createOrderCommand = new CreateOrderCommand("1", 4);

        //when
        var persitedOrder = orderFacade.createOrder(createOrderCommand);

        //then
        assertThat(persitedOrder.getId()).isNotNull();
    }
}