package com.bookstore.order.domain.model.event;

import com.bookstore.order.domain.model.Address;
import com.bookstore.order.domain.model.Customer;
import com.bookstore.order.domain.model.OrderItem;

import java.time.LocalDateTime;
import java.util.Set;

public record OrderCreatedEvent(String eventId,
                                String orderNumber,
                                Set<OrderItem> items,
                                Customer customer,
                                Address deliveryAddress,
                                LocalDateTime createdAt) {
}
