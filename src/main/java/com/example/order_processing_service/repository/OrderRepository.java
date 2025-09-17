package com.example.order_processing_service.repository;

import com.example.order_processing_service.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity,Long> {
    Optional<OrderEntity> findByOrderId(String orderId);

    List<OrderEntity> findByCreatedAtAfter(Timestamp startOfDay);
}
