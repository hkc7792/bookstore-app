package com.bookstore.order.domain.model.event;

import com.bookstore.order.config.ApplicationProperties;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ApplicationProperties properties;

    public void publish(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                properties.orderEventsExchange(), properties.newOrdersQueue(), event);
    }
}
