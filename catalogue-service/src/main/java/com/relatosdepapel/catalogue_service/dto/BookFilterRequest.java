package com.relatosdepapel.catalogue_service.dto;

import java.time.LocalDate;

public class BookFilterRequest {

    private String title;
    private String author;
    private LocalDate publicationDateFrom;
    private LocalDate publicationDateTo;
    private String category;
    private String isbn;
    private Integer ratingFrom;
    private Integer ratingTo;
    private Boolean visible;

    public BookFilterRequest() {
    }

    public BookFilterRequest(String title, String author, LocalDate publicationDateFrom, LocalDate publicationDateTo,
                             String category, String isbn, Integer ratingFrom, Integer ratingTo, Boolean visible) {
        this.title = title;
        this.author = author;
        this.publicationDateFrom = publicationDateFrom;
        this.publicationDateTo = publicationDateTo;
        this.category = category;
        this.isbn = isbn;
        this.ratingFrom = ratingFrom;
        this.ratingTo = ratingTo;
        this.visible = visible;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public LocalDate getPublicationDateFrom() {
        return publicationDateFrom;
    }

    public void setPublicationDateFrom(LocalDate publicationDateFrom) {
        this.publicationDateFrom = publicationDateFrom;
    }

    public LocalDate getPublicationDateTo() {
        return publicationDateTo;
    }

    public void setPublicationDateTo(LocalDate publicationDateTo) {
        this.publicationDateTo = publicationDateTo;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getRatingFrom() {
        return ratingFrom;
    }

    public void setRatingFrom(Integer ratingFrom) {
        this.ratingFrom = ratingFrom;
    }

    public Integer getRatingTo() {
        return ratingTo;
    }

    public void setRatingTo(Integer ratingTo) {
        this.ratingTo = ratingTo;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
}
