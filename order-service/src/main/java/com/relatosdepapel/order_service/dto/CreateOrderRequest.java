package com.relatosdepapel.order_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/**
 * DTO para solicitar la creación de una nueva orden
 */
public class CreateOrderRequest {

    @NotNull(message = "userId no puede ser nulo")
    @Positive(message = "userId debe ser positivo")
    private Long userId;

    @NotNull(message = "bookId no puede ser nulo")
    @Positive(message = "bookId debe ser positivo")
    private Long bookId;

    private LocalDateTime purchaseDate; // Opcional, si no se proporciona usará la fecha actual

    public CreateOrderRequest() {
    }

    public CreateOrderRequest(Long userId, Long bookId) {
        this.userId = userId;
        this.bookId = bookId;
    }

    public CreateOrderRequest(Long userId, Long bookId, LocalDateTime purchaseDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.purchaseDate = purchaseDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
}
