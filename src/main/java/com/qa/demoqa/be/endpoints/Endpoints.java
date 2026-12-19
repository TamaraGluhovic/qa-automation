package com.qa.demoqa.be.endpoints;

/**
 * Centralized DemoQA API endpoint paths (per https://demoqa.com/swagger/).
 */
public final class Endpoints {

    // Account API
    public static final String CREATE_USER = "/Account/v1/User";
    public static final String GENERATE_TOKEN = "/Account/v1/GenerateToken";
    public static final String AUTHORIZED = "/Account/v1/Authorized";
    public static final String USER_BY_ID = "/Account/v1/User/{userId}";

    // BookStore API
    public static final String BOOKS = "/BookStore/v1/Books";
    public static final String BOOK = "/BookStore/v1/Book";
    public static final String BOOK_BY_ISBN = "/BookStore/v1/Books/{isbn}";

    private Endpoints() {
    }
}
