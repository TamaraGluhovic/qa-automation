package com.qa.demoqa.be.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReplaceBookRequest {
    private String userId;
    private String isbn;

    public ReplaceBookRequest() {
    }

    public ReplaceBookRequest(String userId, String isbn) {
        this.userId = userId;
        this.isbn = isbn;
    }

    public String getUserId() {
        return userId;
    }

    public String getIsbn() {
        return isbn;
    }
}
