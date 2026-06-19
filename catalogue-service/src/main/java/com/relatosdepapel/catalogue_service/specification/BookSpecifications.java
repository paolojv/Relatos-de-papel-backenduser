package com.relatosdepapel.catalogue_service.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.relatosdepapel.catalogue_service.dto.BookFilterRequest;
import com.relatosdepapel.catalogue_service.model.Book;

import jakarta.persistence.criteria.Predicate;

public class BookSpecifications {

    /**
     * Crear una especificación personalizada basada en los filtros proporcionados
     * 
     * @param filter objeto BookFilterRequest con los parámetros de búsqueda
     * @return Specification<Book> con todas las condiciones OR combinadas
     */
    public static Specification<Book> filterBooks(BookFilterRequest filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filtro por título (LIKE case-insensitive)
            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + filter.getTitle().toLowerCase() + "%"
                    )
                );
            }

            // Filtro por autor (LIKE case-insensitive)
            if (filter.getAuthor() != null && !filter.getAuthor().isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("author")),
                        "%" + filter.getAuthor().toLowerCase() + "%"
                    )
                );
            }

            // Filtro por rango de fechas de publicación
            if (filter.getPublicationDateFrom() != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("publicationDate"),
                        filter.getPublicationDateFrom()
                    )
                );
            }

            if (filter.getPublicationDateTo() != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("publicationDate"),
                        filter.getPublicationDateTo()
                    )
                );
            }

            // Filtro por categoría (exacto o LIKE)
            if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
                predicates.add(
                    criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("category")),
                        "%" + filter.getCategory().toLowerCase() + "%"
                    )
                );
            }

            // Filtro por ISBN (exacto)
            if (filter.getIsbn() != null && !filter.getIsbn().isBlank()) {
                predicates.add(
                    criteriaBuilder.equal(root.get("isbn"), filter.getIsbn())
                );
            }

            // Filtro por rango de valoración
            if (filter.getRatingFrom() != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("rating"),
                        filter.getRatingFrom()
                    )
                );
            }

            if (filter.getRatingTo() != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(
                        root.get("rating"),
                        filter.getRatingTo()
                    )
                );
            }

            // Filtro por visibilidad (booleano)
            if (filter.getVisible() != null) {
                predicates.add(
                    criteriaBuilder.equal(root.get("visible"), filter.getVisible())
                );
            }

            // Combinar todos los predicados con AND
            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.and(predicates.stream().toArray(Predicate[]::new));
        };
    }

    /**
     * Buscar por título (LIKE)
     */
    public static Specification<Book> titleContains(String title) {
        return (root, query, criteriaBuilder) -> {
            if (title == null || title.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("title")),
                "%" + title.toLowerCase() + "%"
            );
        };
    }

    /**
     * Buscar por autor (LIKE)
     */
    public static Specification<Book> authorContains(String author) {
        return (root, query, criteriaBuilder) -> {
            if (author == null || author.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("author")),
                "%" + author.toLowerCase() + "%"
            );
        };
    }

    /**
     * Buscar por categoría (LIKE)
     */
    public static Specification<Book> categoryContains(String category) {
        return (root, query, criteriaBuilder) -> {
            if (category == null || category.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("category")),
                "%" + category.toLowerCase() + "%"
            );
        };
    }

    /**
     * Buscar por ISBN (exacto)
     */
    public static Specification<Book> isbnEquals(String isbn) {
        return (root, query, criteriaBuilder) -> {
            if (isbn == null || isbn.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("isbn"), isbn);
        };
    }

    /**
     * Filtrar por rango de valoración
     */
    public static Specification<Book> ratingBetween(Integer from, Integer to) {
        return (root, query, criteriaBuilder) -> {
            if (from == null && to == null) {
                return criteriaBuilder.conjunction();
            }
            if (from != null && to != null) {
                return criteriaBuilder.between(root.get("rating"), from, to);
            }
            if (from != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("rating"), from);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("rating"), to);
        };
    }

    /**
     * Filtrar por visibilidad
     */
    public static Specification<Book> isVisible(Boolean visible) {
        return (root, query, criteriaBuilder) -> {
            if (visible == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("visible"), visible);
        };
    }

    /**
     * Filtrar por rango de fechas de publicación
     */
    public static Specification<Book> publicationDateBetween(java.time.LocalDate from, java.time.LocalDate to) {
        return (root, query, criteriaBuilder) -> {
            if (from == null && to == null) {
                return criteriaBuilder.conjunction();
            }
            if (from != null && to != null) {
                return criteriaBuilder.between(root.get("publicationDate"), from, to);
            }
            if (from != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("publicationDate"), from);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("publicationDate"), to);
        };
    }
}
