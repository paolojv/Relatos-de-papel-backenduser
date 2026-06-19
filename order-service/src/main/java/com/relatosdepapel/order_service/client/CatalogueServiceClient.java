package com.relatosdepapel.order_service.client;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.relatosdepapel.order_service.dto.BookResponse;

@Service
public class CatalogueServiceClient {

    private final RestClient restClient;
    private static final String CATALOGUE_SERVICE_URL = "http://catalogue-service";

    public CatalogueServiceClient(RestClient catalogueServiceRestClient) {
        this.restClient = catalogueServiceRestClient;
    }

    public Optional<BookResponse> getBook(Long bookId) {
        try {
            BookResponse book = restClient
                    .get()
                    .uri(CATALOGUE_SERVICE_URL + "/api/books/{id}", bookId)
                    .retrieve()
                    .body(BookResponse.class);
            return Optional.ofNullable(book);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (Exception ex) {
            throw new RuntimeException("Error comunicándose con catalogue-service: " + ex.getMessage(), ex);
        }
    }

    public boolean isBookAvailable(Long bookId) {
        try {
            Optional<BookResponse> book = getBook(bookId);
            return book.isPresent() && Boolean.TRUE.equals(book.get().getVisible());
        } catch (Exception ex) {
            return false;
        }
    }

    public BookResponse validateBook(Long bookId) {
        Optional<BookResponse> book = getBook(bookId);

        if (book.isEmpty()) {
            throw new RuntimeException("El libro con ID " + bookId + " no existe en el catálogo");
        }

        if (!Boolean.TRUE.equals(book.get().getVisible())) {
            throw new RuntimeException("El libro con ID " + bookId + " está oculto y no puede ser ordenado");
        }

        return book.get();
    }
}
