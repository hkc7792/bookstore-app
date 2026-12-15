package com.bookstore.catalog.domain.repository;

import com.bookstore.catalog.domain.model.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {}
