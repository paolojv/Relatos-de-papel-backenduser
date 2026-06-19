package com.relatosdepapel.comms_service.dto;

import java.math.BigDecimal;

public record OrderCreatedEvent(
        Long orderId,
        String customerEmail,
        String customerName,
        BigDecimal totalAmount) {
}
