package com.relatosdepapel.catalogue_service.service.event;

public class BookDeletedEvent {

    private final Long bookId;

    public BookDeletedEvent(Long bookId) {
        this.bookId = bookId;
    }

    public Long getBookId() {
        return bookId;
    }
}
