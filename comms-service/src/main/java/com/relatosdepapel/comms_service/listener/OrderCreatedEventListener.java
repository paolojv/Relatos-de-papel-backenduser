package com.relatosdepapel.comms_service.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.relatosdepapel.comms_service.config.RabbitMqProperties;
import com.relatosdepapel.comms_service.dto.OrderCreatedEvent;
import com.relatosdepapel.comms_service.service.OrderEmailService;

@Component
public class OrderCreatedEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderCreatedEventListener.class);

    private final OrderEmailService orderEmailService;

    public OrderCreatedEventListener(OrderEmailService orderEmailService) {
        this.orderEmailService = orderEmailService;
    }

    @RabbitListener(queues = RabbitMqProperties.ORDER_EVENTS_QUEUE)
    public void onOrderCreated(OrderCreatedEvent event) {
        logger.info("OrderCreatedEvent recibido. orderId={}", event.orderId());
        orderEmailService.sendOrderAcceptedMail(event);
    }
}
