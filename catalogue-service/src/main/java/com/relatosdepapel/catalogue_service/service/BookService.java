package com.relatosdepapel.catalogue_service.service;

import com.relatosdepapel.catalogue_service.model.Book;
import com.relatosdepapel.catalogue_service.repository.BookRepository;
import com.relatosdepapel.catalogue_service.service.event.BookDeletedEvent;
import com.relatosdepapel.catalogue_service.service.event.BookUpsertedEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressWarnings("null")
public class BookService {

    private final BookRepository bookRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BookService(
            BookRepository bookRepository,
            ApplicationEventPublisher eventPublisher) {
        this.bookRepository = bookRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<Book> findAllProducts() {
        return new ArrayList<>(bookRepository.findAll());
    }

    @Transactional(readOnly = true)
    public Optional<Book> findProductById(@NonNull Long id) {
        return bookRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Book> searchProducts(@NonNull String query) {
        String normalizedQuery = query.trim();
        if (normalizedQuery.isEmpty()) {
            return findAllProducts();
        }

        List<Book> matches = new ArrayList<>();
        matches.addAll(bookRepository.findByTitleContainingIgnoreCase(normalizedQuery));
        matches.addAll(bookRepository.findByAuthorContainingIgnoreCase(normalizedQuery));
        matches.addAll(bookRepository.findByCategoryContainingIgnoreCase(normalizedQuery));
        return matches.stream().distinct().toList();
    }

    @Transactional
    public Book createProduct(@NonNull Book book) {
        Book saved = bookRepository.save(book);
        eventPublisher.publishEvent(new BookUpsertedEvent(saved));
        return saved;
    }

    @Transactional
    public Optional<Book> updateProduct(@NonNull Long id, @NonNull Book book) {
        return bookRepository.findById(id)
                .map(existing -> {
                    book.setId(id);
                    Book updated = bookRepository.save(book);
                    eventPublisher.publishEvent(new BookUpsertedEvent(updated));
                    return updated;
                });
    }

    @Transactional
    public boolean deleteProduct(@NonNull Long id) {
        Optional<Book> existing = bookRepository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }

        bookRepository.deleteById(id);
        eventPublisher.publishEvent(new BookDeletedEvent(id));
        return true;
    }
}
