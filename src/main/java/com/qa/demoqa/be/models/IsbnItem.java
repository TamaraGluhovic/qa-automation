package com.qa.demoqa.be.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IsbnItem {
    private String isbn;

    public IsbnItem() {
    }

    public IsbnItem(String isbn) {
        this.isbn = isbn;
    }

    public String getIsbn() {
        return isbn;
    }
}
