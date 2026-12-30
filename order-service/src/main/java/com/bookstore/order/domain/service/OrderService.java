package com.bookstore.order.domain.service;

import com.bookstore.order.domain.mapper.OrderMapper;
import com.bookstore.order.domain.model.dto.CreateOrderRequest;
import com.bookstore.order.domain.model.dto.CreateOrderResponse;
import com.bookstore.order.domain.model.entity.OrderEntity;
import com.bookstore.order.domain.model.event.OrderCreatedEvent;
import com.bookstore.order.domain.model.event.OrderEventPublisher;
import com.bookstore.order.domain.repository.OrderRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class OrderService {

   // private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public CreateOrderResponse createOrder(String userName, CreateOrderRequest request){

        // new order create and save in db
        OrderEntity newOrder = OrderMapper.convertToEntity(request);
        newOrder.setUsername(userName);
        OrderEntity savedOrder = orderRepository.save(newOrder);
        log.info("Created Order with orderNumber={}", savedOrder.getOrderNumber());
        // publish order created event
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                savedOrder.getOrderNumber(),
                request.items(),
                request.customer(),
                request.deliveryAddress(),
                LocalDateTime.now());
        orderEventPublisher.publish(event);
        return new CreateOrderResponse(savedOrder.getOrderNumber());
    }
}
