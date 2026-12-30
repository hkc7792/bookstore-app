package com.bookstore.order.domain.repository;

import com.bookstore.order.domain.model.entity.OrderEntity;

interface OrderRepository extends JpaRepository<OrderEntity, Long> {}
