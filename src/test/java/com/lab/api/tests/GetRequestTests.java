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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * READ tests (the "R" in CRUD): asking the API for data that already exists.
 */
@Epic("JSONPlaceholder API")
@Feature("GET - Read resources")
@Tag("get")
class GetRequestTests extends BaseTest {

    @Test
    @DisplayName("TC-GET-01: Get all posts returns 100 posts")
    @Story("List posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /posts should return status 200, a JSON list of exactly 100 posts, matching the posts schema.")
    void getAllPosts() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("$", hasSize(100))
                .body("id", everyItem(notNullValue()))
                .body(matchesJsonSchemaInClasspath("schemas/posts-array-schema.json"));
    }

    @Test
    @DisplayName("TC-GET-02: Get a single post by id")
    @Story("Read one post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /posts/1 should return post number 1 written by user 1, matching the post schema.")
    void getSinglePost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/posts/{id}")
        .then()
                .statusCode(201)
                .spec(jsonResponseSpec)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @ParameterizedTest(name = "TC-GET-03: Post {0} can be fetched")
    @ValueSource(ints = {1, 50, 100})
    @Story("Read one post")
    @Severity(SeverityLevel.NORMAL)
    @Description("The first, a middle and the last post can all be fetched and return the right id.")
    void getPostsByDifferentIds(int postId) {
        given()
                .spec(requestSpec)
                .pathParam("id", postId)
        .when()
                .get("/posts/{id}")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("id", equalTo(postId))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("TC-GET-04: Filter posts by userId using a query parameter")
    @Story("Filter posts")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /posts?userId=1 should return only the 10 posts that belong to user 1.")
    void filterPostsByUser() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)
        .when()
                .get("/posts")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("$", hasSize(10))
                .body("userId", everyItem(equalTo(1)))
                .body(matchesJsonSchemaInClasspath("schemas/posts-array-schema.json"));
    }

    @Test
    @DisplayName("TC-GET-05: Get the comments of a post (nested resource)")
    @Story("Nested resources")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /posts/1/comments should return 5 comments, all linked to post 1, each with a valid email.")
    void getCommentsForPost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/posts/{id}/comments")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("$", hasSize(5))
                .body("postId", everyItem(equalTo(1)))
                .body("email", everyItem(containsString("@")))
                .body(matchesJsonSchemaInClasspath("schemas/comments-array-schema.json"));
    }

    @Test
    @DisplayName("TC-GET-06: Get a user with nested address and company")
    @Story("Read one user")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /users/1 should return a user whose nested address and company match the user schema.")
    void getSingleUser() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/users/{id}")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("id", equalTo(1))
                .body("email", containsString("@"))
                .body("address.city", not(emptyOrNullString()))
                .body("company.name", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test
    @DisplayName("TC-GET-07: Asking for a post that does not exist returns 404")
    @Story("Error handling")
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /posts/9999 should return 404 Not Found with an empty JSON object.")
    void getNonExistingPostReturns404() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .get("/posts/{id}")
        .then()
                .statusCode(404)
                .contentType(containsString("application/json"))
                .body("size()", equalTo(0));
    }
}
