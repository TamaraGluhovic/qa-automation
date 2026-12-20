package com.qa.demoqa.be.tests;

import com.qa.demoqa.be.base.BaseBeTest;
import com.qa.demoqa.be.models.CreateUserResponse;
import com.qa.demoqa.be.models.ErrorResponse;
import com.qa.demoqa.be.models.TokenResponse;
import com.qa.demoqa.be.models.UserRequest;
import com.qa.demoqa.be.spec.ApiSpecFactory;
import com.qa.demoqa.utils.TestDataFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Negative API test scenarios for DemoQA Account endpoints.
 */
public class AccountNegativeApiTest extends BaseBeTest {

    private String createdUserId;
    private String createdUserToken;

    @Test(groups = {"be", "negative"}, description = "Creating a user with a weak password must return 400 and error code 1300.")
    public void shouldRejectCreateUserWithWeakPassword() {
        UserRequest request = new UserRequest(
                TestDataFactory.uniqueUsername(), TestDataFactory.weakPassword());

        ErrorResponse error = accountClient.createUser(request)
                .then()
                .spec(ApiSpecFactory.statusResponse(400))
                .extract()
                .as(ErrorResponse.class);

        assertThat(error.getCode()).isEqualTo("1300");
        assertThat(error.getMessage()).containsIgnoringCase("Passwords must have");
    }

    @Test(groups = {"be", "negative"}, description = "Creating a duplicate user must return 406 and error code 1204.")
    public void shouldRejectDuplicateUserCreation() {
        UserRequest request = new UserRequest(
                TestDataFactory.uniqueUsername(), TestDataFactory.validPassword());

        CreateUserResponse created = accountClient.createUser(request)
                .then()
                .spec(ApiSpecFactory.statusResponse(201))
                .extract()
                .as(CreateUserResponse.class);

        this.createdUserId = created.getUserID();
        this.createdUserToken = accountClient.generateToken(request)
                .then()
                .spec(ApiSpecFactory.statusResponse(200))
                .extract()
                .as(TokenResponse.class)
                .getToken();

        ErrorResponse duplicateError = accountClient.createUser(request)
                .then()
                .spec(ApiSpecFactory.statusResponse(406))
                .extract()
                .as(ErrorResponse.class);

        assertThat(duplicateError.getCode()).isEqualTo("1204");
        assertThat(duplicateError.getMessage()).containsIgnoringCase("User exists");
    }

    @Test(groups = {"be", "negative"}, description = "Fetching a user without a bearer token must return 401.")
    public void shouldRejectGetUserWithoutAuthorization() {
        String fakeUserId = "00000000-0000-0000-0000-000000000000";

        ErrorResponse error = accountClient.getUserWithoutAuth(fakeUserId)
                .then()
                .spec(ApiSpecFactory.statusResponse(401))
                .extract()
                .as(ErrorResponse.class);

        assertThat(error.getCode()).isEqualTo("1200");
        assertThat(error.getMessage()).containsIgnoringCase("not authorized");
    }

    @Test(groups = {"be", "negative"}, description = "Creating a user without a password must return 400 and error code 1200.")
    public void shouldRejectCreateUserWithoutPassword() {
        UserRequest request = new UserRequest(
                TestDataFactory.uniqueUsername(), TestDataFactory.withoutPassword());

        ErrorResponse error = accountClient.createUser(request)
                .then()
                .spec(ApiSpecFactory.statusResponse(400))
                .extract()
                .as(ErrorResponse.class);

        assertThat(error.getCode()).isEqualTo("1200");
        assertThat(error.getMessage()).containsIgnoringCase("UserName and Password required.");
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        deleteUserQuietly(createdUserId, createdUserToken);
    }
}
