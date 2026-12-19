package com.qa.demoqa.be.clients;

import com.qa.demoqa.be.endpoints.Endpoints;
import com.qa.demoqa.be.models.AddBooksRequest;
import com.qa.demoqa.be.models.DeleteBookRequest;
import com.qa.demoqa.be.models.ReplaceBookRequest;
import com.qa.demoqa.be.spec.ApiSpecFactory;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * REST client encapsulating DemoQA BookStore API endpoints.
 */
public class BookStoreClient {

    private static final Logger LOG = LoggerFactory.getLogger(BookStoreClient.class);

    public Response getAllBooks() {
        LOG.info("GET {}", Endpoints.BOOKS);
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .when()
                .get(Endpoints.BOOKS);
    }

    public Response getBookByIsbn(String isbn) {
        LOG.info("GET {}?ISBN={}", Endpoints.BOOK, isbn);
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .queryParam("ISBN", isbn)
                .when()
                .get(Endpoints.BOOK);
    }

    public Response addBooks(AddBooksRequest request, String token) {
        LOG.info("POST {} for userId={}", Endpoints.BOOKS, request.getUserId());
        return given()
                .spec(ApiSpecFactory.authenticatedRequest(token))
                .body(request)
                .when()
                .post(Endpoints.BOOKS);
    }

    public Response replaceBook(String oldIsbn, ReplaceBookRequest request, String token) {
        LOG.info("PUT {} -> newIsbn={}", Endpoints.BOOK_BY_ISBN.replace("{isbn}", oldIsbn), request.getIsbn());
        return given()
                .spec(ApiSpecFactory.authenticatedRequest(token))
                .pathParam("isbn", oldIsbn)
                .body(request)
                .when()
                .put(Endpoints.BOOK_BY_ISBN);
    }

    public Response deleteBook(DeleteBookRequest request, String token) {
        LOG.info("DELETE {} isbn={} for userId={}", Endpoints.BOOK, request.getIsbn(), request.getUserId());
        return given()
                .spec(ApiSpecFactory.authenticatedRequest(token))
                .body(request)
                .when()
                .delete(Endpoints.BOOK);
    }
}
