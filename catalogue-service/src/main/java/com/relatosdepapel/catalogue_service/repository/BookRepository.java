package com.relatosdepapel.catalogue_service.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.relatosdepapel.catalogue_service.model.Book;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    /**
     * Buscar libros por título (LIKE)
     */
    List<Book> findByTitleContainingIgnoreCase(String title);

    /**
     * Buscar libros por autor (LIKE)
     */
    List<Book> findByAuthorContainingIgnoreCase(String author);

    /**
     * Buscar libros por categoría (LIKE)
     */
    List<Book> findByCategoryContainingIgnoreCase(String category);

    /**
     * Buscar libros por ISBN (exacto)
     */
    List<Book> findByIsbn(String isbn);

    /**
     * Buscar libros por visibilidad
     */
    List<Book> findByVisible(Boolean visible);

    /**
     * Buscar libros por rango de valoración
     */
    List<Book> findByRatingBetween(Integer ratingFrom, Integer ratingTo);

    /**
     * Buscar libros por rango de fecha de publicación
     */
    List<Book> findByPublicationDateBetween(LocalDate from, LocalDate to);

    /**
     * Consulta personalizada: búsqueda avanzada con múltiples filtros opcionales
     */
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:category IS NULL OR LOWER(b.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "(:isbn IS NULL OR b.isbn = :isbn) AND " +
           "(:ratingFrom IS NULL OR b.rating >= :ratingFrom) AND " +
           "(:ratingTo IS NULL OR b.rating <= :ratingTo) AND " +
           "(:visible IS NULL OR b.visible = :visible) AND " +
           "(:dateFrom IS NULL OR b.publicationDate >= :dateFrom) AND " +
           "(:dateTo IS NULL OR b.publicationDate <= :dateTo)")
    List<Book> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("category") String category,
            @Param("isbn") String isbn,
            @Param("ratingFrom") Integer ratingFrom,
            @Param("ratingTo") Integer ratingTo,
            @Param("visible") Boolean visible,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo
    );
}
