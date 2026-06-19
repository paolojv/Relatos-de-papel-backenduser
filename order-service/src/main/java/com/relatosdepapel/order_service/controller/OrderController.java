package com.relatosdepapel.order_service.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.relatosdepapel.order_service.dto.BookResponse;
import com.relatosdepapel.order_service.model.Order;
import com.relatosdepapel.order_service.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@SuppressWarnings("null")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(@PathVariable Long userId) {
        return service.findByUserId(userId);
    }

    @GetMapping("/book/{bookId}")
    public List<Order> getOrdersByBook(@PathVariable Long bookId) {
        return service.findByBookId(bookId);
    }

    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return service.findByStatus(status);
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody Order order) {
        try {
            Order savedOrder = service.createOrder(order);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(savedOrder.getId())
                    .toUri();
            return ResponseEntity.created(location).body(savedOrder);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @RequestBody Order orderDetails) {
        try {
            Order updatedOrder = service.updateOrder(id, orderDetails);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * PATCH /api/orders/{id}/confirm
     * Confirmar una orden (cambiar estado a CONFIRMED)
     */
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<?> confirmOrder(@PathVariable Long id) {
        try {
            Order confirmedOrder = service.confirmOrder(id);
            return ResponseEntity.ok(confirmedOrder);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * PATCH /api/orders/{id}/cancel
     * Cancelar una orden
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        try {
            Order cancelledOrder = service.cancelOrder(id);
            return ResponseEntity.ok(cancelledOrder);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/check/book/{bookId}")
    public ResponseEntity<AvailabilityResponse> checkBookAvailability(@PathVariable Long bookId) {
        boolean available = service.isBookAvailable(bookId);
        return ResponseEntity.ok(new AvailabilityResponse(bookId, available));
    }

    @GetMapping("/book-details/{bookId}")
    public ResponseEntity<?> getBookDetails(@PathVariable Long bookId) {
        Optional<BookResponse> book = service.getBookDetails(bookId);
        return book.isPresent() ? ResponseEntity.ok(book.get()) : ResponseEntity.notFound().build();
    }

    @GetMapping("/user/{userId}/purchased/{bookId}")
    public ResponseEntity<PurchaseHistoryResponse> checkPurchaseHistory(@PathVariable Long userId, @PathVariable Long bookId) {
        boolean purchased = service.userHasPurchasedBook(userId, bookId);
        return ResponseEntity.ok(new PurchaseHistoryResponse(userId, bookId, purchased));
    }

    public static class ErrorResponse {
        private final String message;
        private final long timestamp;

        public ErrorResponse(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        public String getMessage() {
            return message;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }

    public static class AvailabilityResponse {
        public Long bookId;
        public boolean available;

        public AvailabilityResponse(Long bookId, boolean available) {
            this.bookId = bookId;
            this.available = available;
        }

        public Long getBookId() {
            return bookId;
        }

        public boolean isAvailable() {
            return available;
        }
    }

    public static class PurchaseHistoryResponse {
        public Long userId;
        public Long bookId;
        public boolean purchased;

        public PurchaseHistoryResponse(Long userId, Long bookId, boolean purchased) {
            this.userId = userId;
            this.bookId = bookId;
            this.purchased = purchased;
        }

        public Long getUserId() {
            return userId;
        }

        public Long getBookId() {
            return bookId;
        }

        public boolean isPurchased() {
            return purchased;
        }
    }
}
