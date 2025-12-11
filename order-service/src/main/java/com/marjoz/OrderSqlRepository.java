package com.marjoz;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@AllArgsConstructor(access = AccessLevel.PACKAGE)
class OrderSqlRepository implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    @Override
    public Order save(Order order) {
        return orderJpaRepository.save(order);
    }
}

interface OrderRepository {

    Order save(Order order);
}

interface OrderJpaRepository extends JpaRepository<Order, UUID> {}