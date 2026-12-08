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
 * CREATE tests (the "C" in CRUD): sending new data to the API.
 *
 * Note: JSONPlaceholder is a practice API. It answers as if it saved the data,
 * but nothing is really stored, so a new post always comes back with id 101.
 */
@Epic("JSONPlaceholder API")
@Feature("POST - Create resources")
@Tag("post")
class PostRequestTests extends BaseTest {

    private static Map<String, Object> newPost(String title, String body, int userId) {
        Map<String, Object> post = new HashMap<>();
        post.put("title", title);
        post.put("body", body);
        post.put("userId", userId);
        return post;
    }

    @Test
    @DisplayName("TC-POST-01: Create a new post")
    @Story("Create post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST /posts with a title, body and userId should return 201 Created, echo the data back and assign id 101.")
    void createPost() {
        Map<String, Object> payload = newPost("REST Assured lab", "Created by an automated test", 1);

        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .spec(jsonResponseSpec)
                .body("id", equalTo(101))
                .body("title", equalTo(payload.get("title")))
                .body("body", equalTo(payload.get("body")))
                .body("userId", equalTo(payload.get("userId")))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("TC-POST-02: Create a post with special and non-English characters")
    @Story("Create post")
    @Severity(SeverityLevel.NORMAL)
    @Description("Accents, symbols and emoji must survive the round trip unchanged (UTF-8 handling).")
    void createPostWithSpecialCharacters() {
        Map<String, Object> payload = newPost("Café & Résumé – ünïcödé ✓", "Sawubona! Molo! Dumela! 🚀", 7);

        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post("/posts")
        .then()
                .statusCode(201)
                .spec(jsonResponseSpec)
                .body("title", equalTo(payload.get("title")))
                .body("body", equalTo(payload.get("body")))
                .body("userId", equalTo(7));
    }

    @Test
    @DisplayName("TC-POST-03: Create a comment on a post")
    @Story("Create comment")
    @Severity(SeverityLevel.NORMAL)
    @Description("POST /comments should return 201 Created and echo back the comment fields.")
    void createComment() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("postId", 1);
        payload.put("name", "Lab tester");
        payload.put("email", "tester@example.com");
        payload.put("body", "Great post!");

        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post("/comments")
        .then()
                .statusCode(201)
                .spec(jsonResponseSpec)
                .body("id", notNullValue())
                .body("postId", equalTo(1))
                .body("email", equalTo("tester@example.com"));
    }
}
