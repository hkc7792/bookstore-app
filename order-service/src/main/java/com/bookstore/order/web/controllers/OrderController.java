package com.bookstore.order.web.controllers;

import com.bookstore.order.domain.model.dto.CreateOrderRequest;
import com.bookstore.order.domain.model.dto.CreateOrderResponse;
import com.bookstore.order.domain.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreateOrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        String userName = "siva"; // temporary placeholder until Security/JWT is wired
        log.info("Creating order for user: {}", userName);
        return orderService.createOrder(userName, request);
    }
}
