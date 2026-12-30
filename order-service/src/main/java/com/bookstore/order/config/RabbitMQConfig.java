package com.bookstore.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
class RabbitMQConfig {

    private final ApplicationProperties properties = null;

    RabbitMQConfig(ApplicationProperties properties) {
        this.properties = properties;
    }

    DirectExchange  exchange(){
                return new DirectExchange(properties.orderEventsExchange());
    }

    // Queue Creation
    @Bean
    Queue newOrdersQueue() {
        return QueueBuilder.durable(properties.newOrdersQueue()).build();
    }

    @Bean
    Queue deliveredOrdersQueue() {
        return QueueBuilder.durable(properties.deliveredOrdersQueue()).build();
    }

    @Bean
    Queue cancelledOrdersQueue() {
        return QueueBuilder.durable(properties.cancelledOrdersQueue()).build();
    }

    @Bean
    Queue errorOrdersQueue() {
        return QueueBuilder.durable(properties.errorOrdersQueue()).build();
    }

    // binding queue to exchange with routing key
    @Bean
    Binding newOrdersQueueBinding() {
        return BindingBuilder
                // queue bind
                .bind(newOrdersQueue())
                //  exchange bind
                .to(exchange())
                // with routing key
                .with(properties.newOrdersQueue());
    }

    @Bean
    Binding deliveredOrdersQueueBinding() {
        return BindingBuilder.bind(deliveredOrdersQueue())
                .to(exchange())
                .with(properties.deliveredOrdersQueue());
    }

    @Bean
    Binding cancelledOrdersQueueBinding() {
        return BindingBuilder.bind(cancelledOrdersQueue())
                .to(exchange())
                .with(properties.cancelledOrdersQueue());
    }

    @Bean
    Binding errorOrdersQueueBinding() {
        return BindingBuilder.bind(errorOrdersQueue())
                .to(exchange())
                .with(properties.errorOrdersQueue());
    }

    @Bean
    JacksonJsonMessageConverter jacksonConverter(JsonMapper mapper) {
        return new JacksonJsonMessageConverter(mapper, "com.bookstore.*");
    }

    @Bean
    RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory, JacksonJsonMessageConverter converter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }
}
