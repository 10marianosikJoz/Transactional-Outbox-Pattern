package com.marjoz;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/orders")
@RestController
@AllArgsConstructor
class OrderController {

    private final OrderFacade orderFacade;

    @PostMapping
    Order createOrder(@RequestBody CreateOrderCommand createOrderCommand) {
        return orderFacade.createOrder(createOrderCommand);
    }
}