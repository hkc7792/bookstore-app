package com.bookstore.order.domain.model.event;

import com.bookstore.order.config.ApplicationProperties;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ApplicationProperties properties;

    void publish(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                properties.orderEventsExchange(), properties.newOrdersQueue(), event);
    }
}
