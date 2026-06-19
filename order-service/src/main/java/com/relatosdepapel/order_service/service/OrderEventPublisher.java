package com.relatosdepapel.order_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.relatosdepapel.order_service.config.RabbitMqProperties;
import com.relatosdepapel.order_service.dto.OrderCreatedEvent;

@Service
public class OrderEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMqProperties.ORDER_EVENTS_EXCHANGE,
                RabbitMqProperties.ORDER_CREATED_ROUTING_KEY,
                event);

        logger.info("Evento OrderCreatedEvent publicado. orderId={}", event.orderId());
    }
}
