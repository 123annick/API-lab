package com.lab.api.tests;

import com.lab.api.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * UPDATE tests (the "U" in CRUD): changing data that already exists.
 * PUT replaces the whole record; PATCH changes only the fields you send.
 */
@Epic("JSONPlaceholder API")
@Feature("PUT - Update resources")
@Tag("put")
class PutRequestTests extends BaseTest {

    @Test
    @DisplayName("TC-PUT-01: Replace an existing post with PUT")
    @Story("Update post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /posts/1 with a full new record should return 200 and the updated fields.")
    void updatePostWithPut() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", 1);
        payload.put("title", "Updated title");
        payload.put("body", "Updated body text");
        payload.put("userId", 1);

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(payload)
        .when()
                .put("/posts/{id}")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("id", equalTo(1))
                .body("title", equalTo("Updated title"))
                .body("body", equalTo("Updated body text"))
                .body("userId", equalTo(1))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("TC-PUT-02: Change only the title with PATCH")
    @Story("Partial update")
    @Severity(SeverityLevel.NORMAL)
    @Description("PATCH /posts/1 with only a new title should change the title and keep the other fields.")
    void partiallyUpdatePostWithPatch() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", "Only the title changed");

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(payload)
        .when()
                .patch("/posts/{id}")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("id", equalTo(1))
                .body("title", equalTo("Only the title changed"))
                .body("body", not(emptyOrNullString()))
                .body("userId", equalTo(1));
    }

    @Test
    @DisplayName("TC-PUT-03: Updating a post that does not exist is rejected")
    @Story("Error handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("PUT /posts/9999 must not succeed. JSONPlaceholder answers with a 5xx server error for this case.")
    void updateNonExistingPostFails() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", "Ghost post");
        payload.put("body", "Should not be saved");
        payload.put("userId", 1);

        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
                .body(payload)
        .when()
                .put("/posts/{id}")
        .then()
                .statusCode(greaterThanOrEqualTo(400));
    }
}
