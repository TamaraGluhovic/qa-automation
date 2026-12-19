package com.qa.demoqa.be.tests;

import com.qa.demoqa.be.base.BaseBeTest;
import com.qa.demoqa.be.models.AddBooksRequest;
import com.qa.demoqa.be.models.Book;
import com.qa.demoqa.be.models.BooksListResponse;
import com.qa.demoqa.be.models.CreateUserResponse;
import com.qa.demoqa.be.models.DeleteBookRequest;
import com.qa.demoqa.be.models.IsbnItem;
import com.qa.demoqa.be.models.ReplaceBookRequest;
import com.qa.demoqa.be.models.TokenResponse;
import com.qa.demoqa.be.models.UserRequest;
import com.qa.demoqa.be.models.UserResponse;
import com.qa.demoqa.be.spec.ApiSpecFactory;
import com.qa.demoqa.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end positive API flow covering Account and BookStore CRUD operations:
 * Create User -> Authenticate -> Get Books -> Add Book -> Verify ->
 * Replace Book -> Verify -> Delete Book -> Verify -> Cleanup.
 */
public class BookStoreFlowTest extends BaseBeTest {

    private final String username = TestDataFactory.uniqueUsername();
    private final String password = TestDataFactory.validPassword();
    private final UserRequest credentials = new UserRequest(username, password);

    private String userId;
    private String token;
    private String firstBookIsbn;
    private String secondBookIsbn;

    @Test(priority = 1, groups = {"be", "positive"})
    public void shouldCreateNewUser() {
        Response response = accountClient.createUser(credentials)
                .then()
                .spec(ApiSpecFactory.statusResponse(201))
                .extract()
                .response();

        CreateUserResponse created = response.as(CreateUserResponse.class);
        assertThat(created.getUserID()).isNotBlank();
        assertThat(created.getUsername()).isEqualTo(username);
        assertThat(created.getBooks()).isEmpty();

        this.userId = created.getUserID();
    }

    @Test(priority = 2, dependsOnMethods = "shouldCreateNewUser", groups = {"be", "positive"})
    public void shouldAuthenticateUser() {
        Response tokenRes = accountClient.generateToken(credentials)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .response();

        TokenResponse tokenBody = tokenRes.as(TokenResponse.class);
        assertThat(tokenBody.getStatus()).isEqualTo("Success");
        assertThat(tokenBody.getToken()).isNotBlank();
        this.token = tokenBody.getToken();

        Response authRes = accountClient.isAuthorized(credentials)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .response();

        assertThat(authRes.as(Boolean.class)).isTrue();
    }

    @Test(priority = 3, dependsOnMethods = "shouldAuthenticateUser", groups = {"be", "positive"})
    public void shouldFetchAvailableBooks() {
        Response response = bookStoreClient.getAllBooks()
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .response();

        BooksListResponse catalog = response.as(BooksListResponse.class);
        List<Book> books = catalog.getBooks();

        assertThat(books)
                .as("BookStore catalog should contain at least two books for add/replace testing")
                .hasSizeGreaterThanOrEqualTo(2);
        assertThat(books).allSatisfy(book -> {
            assertThat(book.getIsbn()).isNotBlank();
            assertThat(book.getTitle()).isNotBlank();
        });

        this.firstBookIsbn = books.get(0).getIsbn();
        this.secondBookIsbn = books.get(1).getIsbn();
    }

    @Test(priority = 4, dependsOnMethods = "shouldFetchAvailableBooks", groups = {"be", "positive"})
    public void shouldAddBookToUserCollection() {
        AddBooksRequest request = new AddBooksRequest(
                userId, Collections.singletonList(new IsbnItem(firstBookIsbn)));

        Response response = bookStoreClient.addBooks(request, token)
                .then()
                .spec(ApiSpecFactory.statusResponse(201))
                .extract()
                .response();

        List<String> addedIsbns = response.jsonPath().getList("books.isbn");
        assertThat(addedIsbns).containsExactly(firstBookIsbn);
    }

    @Test(priority = 5, dependsOnMethods = "shouldAddBookToUserCollection", groups = {"be", "positive"})
    public void shouldVerifyBookWasAdded() {
        UserResponse user = accountClient.getUser(userId, token)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .as(UserResponse.class);

        assertThat(user.getUserId()).isEqualTo(userId);
        assertThat(user.getBooks())
                .extracting(Book::getIsbn)
                .containsExactly(firstBookIsbn);
    }

    @Test(priority = 6, dependsOnMethods = "shouldVerifyBookWasAdded", groups = {"be", "positive"})
    public void shouldReplaceBookInUserCollection() {
        ReplaceBookRequest request = new ReplaceBookRequest(userId, secondBookIsbn);

        UserResponse updated = bookStoreClient.replaceBook(firstBookIsbn, request, token)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .as(UserResponse.class);

        assertThat(updated.getUserId()).isEqualTo(userId);
        assertThat(updated.getBooks())
                .extracting(Book::getIsbn)
                .containsExactly(secondBookIsbn);
    }

    @Test(priority = 7, dependsOnMethods = "shouldReplaceBookInUserCollection", groups = {"be", "positive"})
    public void shouldRemoveBookFromUserCollection() {
        DeleteBookRequest request = new DeleteBookRequest(secondBookIsbn, userId);

        bookStoreClient.deleteBook(request, token)
                .then()
                .statusCode(204);
    }

    @Test(priority = 8, dependsOnMethods = "shouldRemoveBookFromUserCollection", groups = {"be", "positive"})
    public void shouldVerifyBookWasRemoved() {
        UserResponse user = accountClient.getUser(userId, token)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .as(UserResponse.class);

        assertThat(user.getBooks())
                .as("User's book collection should be empty after deleting the book")
                .isEmpty();
    }

    @AfterClass(alwaysRun = true)
    public void cleanUpTestUser() {
        deleteUserQuietly(userId, token);
    }
}
