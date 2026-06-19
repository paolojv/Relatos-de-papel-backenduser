package com.relatosdepapel.order_service.repository;

import com.relatosdepapel.order_service.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Encontrar órdenes por usuario
     */
    List<Order> findByUserId(Long userId);

    /**
     * Encontrar órdenes por libro
     */
    List<Order> findByBookId(Long bookId);

    /**
     * Encontrar órdenes por estado
     */
    List<Order> findByStatus(String status);

    /**
     * Encontrar órdenes confirmadas de un usuario
     */
    List<Order> findByUserIdAndStatus(Long userId, String status);

    /**
     * Contar órdenes de un usuario para un libro específico
     */
    long countByUserIdAndBookId(Long userId, Long bookId);

    /**
     * Búsqueda de órdenes por rango de fechas
     */
    @Query("SELECT o FROM Order o WHERE o.purchaseDate BETWEEN :from AND :to ORDER BY o.purchaseDate DESC")
    List<Order> findOrdersByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
