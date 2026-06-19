package com.relatosdepapel.catalogue_service.service;

import com.relatosdepapel.catalogue_service.model.Book;
import com.relatosdepapel.catalogue_service.model.BookDocument;
import com.relatosdepapel.catalogue_service.repository.BookSearchRepository;
import com.relatosdepapel.catalogue_service.service.event.BookDeletedEvent;
import com.relatosdepapel.catalogue_service.service.event.BookUpsertedEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty(name = "catalogue.search.elasticsearch.enabled", havingValue = "true")
public class BookSearchSyncListener {

    private final BookSearchRepository bookSearchRepository;

    public BookSearchSyncListener(BookSearchRepository bookSearchRepository) {
        this.bookSearchRepository = bookSearchRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookUpserted(BookUpsertedEvent event) {
        Book book = event.getBook();
        BookDocument document = toDocument(book);
        bookSearchRepository.save(document);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookDeleted(BookDeletedEvent event) {
        bookSearchRepository.deleteById(event.getBookId().toString());
    }

    private BookDocument toDocument(Book book) {
        return new BookDocument(
                book.getId() != null ? book.getId().toString() : null,
                book.getTitle(),
                book.getAuthor(),
                null,
                book.getCategory(),
                book.getIsbn(),
                book.getPublicationDate(),
                book.getRating(),
                book.getVisible());
    }
}
