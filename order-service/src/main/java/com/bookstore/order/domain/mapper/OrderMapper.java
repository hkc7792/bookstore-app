package com.bookstore.order.domain.mapper;

import com.bookstore.order.domain.model.OrderItem;
import com.bookstore.order.domain.model.dto.CreateOrderRequest;
import com.bookstore.order.domain.model.entity.OrderEntity;
import com.bookstore.order.domain.model.entity.OrderItemEntity;
import com.bookstore.orders.domain.models.OrderStatus;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

package com.bookstore.orders.domain;

class OrderMapper {

    static OrderEntity convertToEntity(CreateOrderRequest request) {
        OrderEntity newOrder = new OrderEntity();
        newOrder.setOrderNumber(UUID.randomUUID().toString());
        newOrder.setStatus(OrderStatus.NEW);
        newOrder.setCustomer(request.customer());
        newOrder.setDeliveryAddress(request.deliveryAddress());

        Set<OrderItemEntity> orderItems = new HashSet<>();
        for (OrderItem item : request.items()) {
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setCode(item.code());
            orderItem.setName(item.name());
            orderItem.setPrice(item.price());
            orderItem.setQuantity(item.quantity());
            orderItem.setOrder(newOrder);
            orderItems.add(orderItem);
        }
        newOrder.setItems(orderItems);
        return newOrder;
    }
}
