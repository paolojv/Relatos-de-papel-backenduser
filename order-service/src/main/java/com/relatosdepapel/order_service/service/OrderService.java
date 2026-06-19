package com.relatosdepapel.order_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.relatosdepapel.order_service.client.CatalogueServiceClient;
import com.relatosdepapel.order_service.dto.BookResponse;
import com.relatosdepapel.order_service.dto.OrderCreatedEvent;
import com.relatosdepapel.order_service.model.Order;
import com.relatosdepapel.order_service.repository.OrderRepository;

@Service
@SuppressWarnings("null")
public class OrderService {

    private final OrderRepository repository;
    private final CatalogueServiceClient catalogueServiceClient;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(
            OrderRepository repository,
            CatalogueServiceClient catalogueServiceClient,
            OrderEventPublisher orderEventPublisher) {
        this.repository = repository;
        this.catalogueServiceClient = catalogueServiceClient;
        this.orderEventPublisher = orderEventPublisher;
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Optional<Order> findById(@NonNull Long id) {
        return repository.findById(id);
    }

    public List<Order> findByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    public List<Order> findByBookId(Long bookId) {
        return repository.findByBookId(bookId);
    }

    public List<Order> findByStatus(String status) {
        return repository.findByStatus(status);
    }

    public List<Order> findConfirmedOrdersByUser(Long userId) {
        return repository.findByUserIdAndStatus(userId, "CONFIRMED");
    }

    public Order createOrder(@NonNull Order order) {
        catalogueServiceClient.validateBook(order.getBookId());

        if (order.getPurchaseDate() == null) {
            order.setPurchaseDate(LocalDateTime.now());
        }

        order.setStatus("PENDING");
        Order savedOrder = repository.save(order);

        orderEventPublisher.publishOrderCreated(new OrderCreatedEvent(
            savedOrder.getId(),
            savedOrder.getCustomerEmail(),
            savedOrder.getCustomerName(),
            savedOrder.getTotalAmount()));

        return savedOrder;
    }

    public Order saveWithoutValidation(@NonNull Order order) {
        if (order.getPurchaseDate() == null) {
            order.setPurchaseDate(LocalDateTime.now());
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        return repository.save(order);
    }

    public Order updateOrder(@NonNull Long id, @NonNull Order orderDetails) {
        return repository.findById(id).map(order -> {
            if (orderDetails.getStatus() != null) {
                order.setStatus(orderDetails.getStatus());
            }
            if (orderDetails.getPurchaseDate() != null) {
                order.setPurchaseDate(orderDetails.getPurchaseDate());
            }
            return repository.save(order);
        }).orElseThrow(() -> new RuntimeException("Orden no encontrada con ID: " + id));
    }

    public Order confirmOrder(@NonNull Long id) {
        return repository.findById(id).map(order -> {
            order.setStatus("CONFIRMED");
            return repository.save(order);
        }).orElseThrow(() -> new RuntimeException("Orden no encontrada con ID: " + id));
    }

    public Order cancelOrder(@NonNull Long id) {
        return repository.findById(id).map(order -> {
            order.setStatus("CANCELLED");
            return repository.save(order);
        }).orElseThrow(() -> new RuntimeException("Orden no encontrada con ID: " + id));
    }

    public void deleteOrder(@NonNull Long id) {
        repository.deleteById(id);
    }

    public List<Order> findOrdersByDateRange(LocalDateTime from, LocalDateTime to) {
        return repository.findOrdersByDateRange(from, to);
    }

    public boolean userHasPurchasedBook(Long userId, Long bookId) {
        return repository.countByUserIdAndBookId(userId, bookId) > 0;
    }

    public boolean isBookAvailable(Long bookId) {
        return catalogueServiceClient.isBookAvailable(bookId);
    }

    public Optional<BookResponse> getBookDetails(Long bookId) {
        return catalogueServiceClient.getBook(bookId);
    }
}
