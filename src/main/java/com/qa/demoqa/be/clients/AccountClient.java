package com.qa.demoqa.be.clients;

import com.qa.demoqa.be.endpoints.Endpoints;
import com.qa.demoqa.be.models.UserRequest;
import com.qa.demoqa.be.spec.ApiSpecFactory;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * REST client encapsulating DemoQA Account API endpoints.
 */
public class AccountClient {

    private static final Logger LOG = LoggerFactory.getLogger(AccountClient.class);

    public Response createUser(UserRequest request) {
        LOG.info("POST {} for user '{}'", Endpoints.CREATE_USER, request.getUserName());
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .body(request)
                .when()
                .post(Endpoints.CREATE_USER);
    }

    public Response generateToken(UserRequest request) {
        LOG.info("POST {} for user '{}'", Endpoints.GENERATE_TOKEN, request.getUserName());
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .body(request)
                .when()
                .post(Endpoints.GENERATE_TOKEN);
    }

    public Response isAuthorized(UserRequest request) {
        LOG.info("POST {} for user '{}'", Endpoints.AUTHORIZED, request.getUserName());
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .body(request)
                .when()
                .post(Endpoints.AUTHORIZED);
    }

    public Response getUser(String userId, String token) {
        LOG.info("GET {} (authenticated)", Endpoints.USER_BY_ID.replace("{userId}", userId));
        return given()
                .spec(ApiSpecFactory.authenticatedRequest(token))
                .pathParam("userId", userId)
                .when()
                .get(Endpoints.USER_BY_ID);
    }

    public Response getUserWithoutAuth(String userId) {
        LOG.info("GET {} (unauthenticated)", Endpoints.USER_BY_ID.replace("{userId}", userId));
        return given()
                .spec(ApiSpecFactory.baseRequest())
                .pathParam("userId", userId)
                .when()
                .get(Endpoints.USER_BY_ID);
    }

    public Response deleteUser(String userId, String token) {
        LOG.info("DELETE {}", Endpoints.USER_BY_ID.replace("{userId}", userId));
        return given()
                .spec(ApiSpecFactory.authenticatedRequest(token))
                .pathParam("userId", userId)
                .when()
                .delete(Endpoints.USER_BY_ID);
    }
}
