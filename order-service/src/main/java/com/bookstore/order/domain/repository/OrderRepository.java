package com.bookstore.order.domain.repository;

import com.bookstore.order.domain.model.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {}
