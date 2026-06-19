package com.relatosdepapel.comms_service.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.relatosdepapel.comms_service.dto.OrderCreatedEvent;

@Service
public class OrderEmailService {

    private static final Logger logger = LoggerFactory.getLogger(OrderEmailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public OrderEmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from:no-reply@relatosdepapel.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendOrderAcceptedMail(OrderCreatedEvent event) {
        if (event.customerEmail() == null || event.customerEmail().isBlank()) {
            logger.warn("No se envía email para orderId={} porque customerEmail está vacío", event.orderId());
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(event.customerEmail());
        message.setSubject("Pedido aceptado #" + event.orderId());
        message.setText(buildPlainTextTemplate(event));

        mailSender.send(message);
        logger.info("Email de pedido aceptado enviado a {} para orderId={}", event.customerEmail(), event.orderId());
    }

    private String buildPlainTextTemplate(OrderCreatedEvent event) {
        BigDecimal amount = event.totalAmount() == null ? BigDecimal.ZERO : event.totalAmount();
        String customerName = (event.customerName() == null || event.customerName().isBlank())
                ? "cliente"
                : event.customerName();

        return "Hola " + customerName + ",\n\n"
                + "Tu pedido fue aceptado correctamente.\n"
                + "- Order ID: " + event.orderId() + "\n"
                + "- Total: " + amount + "\n\n"
                + "Gracias por comprar en Relatos de Papel.\n";
    }
}
