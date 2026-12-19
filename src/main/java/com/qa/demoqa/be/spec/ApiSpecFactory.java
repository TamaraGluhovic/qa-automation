package com.qa.demoqa.be.spec;

import com.qa.demoqa.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Reusable REST Assured request and response specifications.
 */
public final class ApiSpecFactory {

    private static final RequestSpecification BASE_REQUEST_SPEC = new RequestSpecBuilder()
            .setBaseUri(ConfigManager.getApiBaseUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .log(LogDetail.URI)
            .build();

    private static final ResponseSpecification JSON_RESPONSE_SPEC = new ResponseSpecBuilder()
            .expectContentType(ContentType.JSON)
            .build();

    private ApiSpecFactory() {
    }

    public static RequestSpecification baseRequest() {
        return BASE_REQUEST_SPEC;
    }

    public static RequestSpecification authenticatedRequest(String bearerToken) {
        return new RequestSpecBuilder()
                .addRequestSpecification(BASE_REQUEST_SPEC)
                .addHeader("Authorization", "Bearer " + bearerToken)
                .build();
    }

    public static ResponseSpecification jsonResponse() {
        return JSON_RESPONSE_SPEC;
    }

    public static ResponseSpecification statusResponse(int expectedStatusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedStatusCode)
                .expectContentType(ContentType.JSON)
                .build();
    }
}
