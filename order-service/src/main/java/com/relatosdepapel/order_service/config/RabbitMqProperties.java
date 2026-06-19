package com.relatosdepapel.order_service.config;

public final class RabbitMqProperties {

    private RabbitMqProperties() {
    }

    public static final String ORDER_EVENTS_QUEUE = "orders.created.queue";
    public static final String ORDER_EVENTS_EXCHANGE = "orders.events.exchange";
    public static final String ORDER_CREATED_ROUTING_KEY = "orders.created";
}
