package com.bookstore.order.domain.model.dto;

import com.bookstore.order.domain.model.Address;
import com.bookstore.order.domain.model.Customer;
import com.bookstore.order.domain.model.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateOrderRequest(@Valid @NotEmpty(message = "Items cannot be empty") Set<OrderItem> items,
                                 @Valid Customer customer,
                                 @Valid Address deliveryAddress) {
}
