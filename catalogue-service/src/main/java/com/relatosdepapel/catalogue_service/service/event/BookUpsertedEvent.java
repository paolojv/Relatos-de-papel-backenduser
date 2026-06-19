package com.relatosdepapel.catalogue_service.service.event;

import com.relatosdepapel.catalogue_service.model.Book;

public class BookUpsertedEvent {

    private final Book book;

    public BookUpsertedEvent(Book book) {
        this.book = book;
    }

    public Book getBook() {
        return book;
    }
}
