package com.qa.demoqa.be.tests;

import com.qa.demoqa.be.base.BaseBeTest;
import com.qa.demoqa.be.models.AddBooksRequest;
import com.qa.demoqa.be.models.CreateUserResponse;
import com.qa.demoqa.be.models.ErrorResponse;
import com.qa.demoqa.be.models.IsbnItem;
import com.qa.demoqa.be.models.TokenResponse;
import com.qa.demoqa.be.models.UserRequest;
import com.qa.demoqa.be.spec.ApiSpecFactory;
import com.qa.demoqa.utils.TestDataFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Negative API test scenarios for DemoQA BookStore endpoints.
 */
public class BookStoreNegativeApiTest extends BaseBeTest {

    private static final String NON_EXISTENT_ISBN = "0000000000000";

    private String userId;
    private String token;

    @BeforeClass(alwaysRun = true)
    public void createTestUser() {
        UserRequest credentials = new UserRequest(
                TestDataFactory.uniqueUsername(), TestDataFactory.validPassword());

        this.userId = accountClient.createUser(credentials)
                .then()
                .spec(ApiSpecFactory.statusResponse(201))
                .extract()
                .as(CreateUserResponse.class)
                .getUserID();

        this.token = accountClient.generateToken(credentials)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .as(TokenResponse.class)
                .getToken();
    }

    @Test(groups = {"be", "negative"}, description = "Adding a non-existent ISBN to user's collection must return 400 and code 1205.")
    public void shouldRejectAddBookWithInvalidIsbn() {
        AddBooksRequest request = new AddBooksRequest(
                userId, Collections.singletonList(new IsbnItem(NON_EXISTENT_ISBN)));

        ErrorResponse error = bookStoreClient.addBooks(request, token)
                .then()
                .spec(ApiSpecFactory.statusResponse(400))
                .extract()
                .as(ErrorResponse.class);

        assertThat(error.getCode()).isEqualTo("1205");
        assertThat(error.getMessage()).containsIgnoringCase("ISBN supplied is not available");
    }

    @Test(groups = {"be", "negative"}, description = "Fetching a book with a non-existent ISBN must return 400 and code 1205.")
    public void shouldRejectGetBookWithNonExistentIsbn() {
        ErrorResponse error = bookStoreClient.getBookByIsbn(NON_EXISTENT_ISBN)
                .then()
                .spec(ApiSpecFactory.statusResponse(400))
                .extract()
                .as(ErrorResponse.class);

        assertThat(error.getCode()).isEqualTo("1205");
        assertThat(error.getMessage()).containsIgnoringCase("ISBN supplied is not available");
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        deleteUserQuietly(userId, token);
    }
}
