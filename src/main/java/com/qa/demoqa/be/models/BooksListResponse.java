package com.qa.demoqa.be.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BooksListResponse {
    private List<Book> books;

    public List<Book> getBooks() {
        return books;
    }
}
