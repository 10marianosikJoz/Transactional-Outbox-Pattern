package com.marjoz;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@AllArgsConstructor(access = AccessLevel.PACKAGE)
class OrderProjectionSqlRepository implements OrderProjectionRepository {

    private final OrderProjectionJpaRepository orderProjectionJpaRepository;

    @Override
    public boolean existsById(UUID orderId) {
        return orderProjectionJpaRepository.existsById(orderId);
    }

    @Override
    public void save(OrderProjection orderProjection) {
        orderProjectionJpaRepository.save(orderProjection);
    }

    @Override
    public void deleteAll() {
        orderProjectionJpaRepository.deleteAll();
    }

    @Override
    public List<OrderProjection> findAll() {
        return orderProjectionJpaRepository.findAll();
    }

    @Override
    public Optional<OrderProjection> findById(UUID id) {
        return orderProjectionJpaRepository.findById(id);
    }
}

interface OrderProjectionRepository {

    boolean existsById(UUID orderId);

    void save(OrderProjection orderProjection);

    void deleteAll();

    List<OrderProjection> findAll();

    Optional<OrderProjection> findById(UUID id);
}

interface OrderProjectionJpaRepository extends JpaRepository<OrderProjection, UUID> {}