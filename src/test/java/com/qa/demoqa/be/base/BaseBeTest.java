package com.qa.demoqa.be.base;

import com.qa.demoqa.be.clients.AccountClient;
import com.qa.demoqa.be.clients.BookStoreClient;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;

/**
 * Base class for all Backend (API) tests.
 * Provides shared API clients and failure-only logging configuration.
 */
public abstract class BaseBeTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected AccountClient accountClient;
    protected BookStoreClient bookStoreClient;

    @BeforeClass(alwaysRun = true)
    public void initClients() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        this.accountClient = new AccountClient();
        this.bookStoreClient = new BookStoreClient();
    }

    /**
     * Best-effort cleanup of test users created during API tests.
     */
    protected void deleteUserQuietly(String userId, String token) {
        if (userId == null || token == null) {
            return;
        }
        try {
            Response response = accountClient.deleteUser(userId, token);
            log.info("Cleanup DELETE user {} -> HTTP {}", userId, response.statusCode());
        } catch (Exception e) {
            log.warn("Failed to clean up user {}: {}", userId, e.getMessage());
        }
    }
}
