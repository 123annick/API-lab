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
import static org.hamcrest.Matchers.*;

/**
 * DELETE tests (the "D" in CRUD): removing data.
 */
@Epic("JSONPlaceholder API")
@Feature("DELETE - Remove resources")
@Tag("delete")
class DeleteRequestTests extends BaseTest {

    @Test
    @DisplayName("TC-DEL-01: Delete an existing post")
    @Story("Delete post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /posts/1 should return 200 OK with an empty JSON object.")
    void deletePost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .delete("/posts/{id}")
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("size()", equalTo(0));
    }

    @ParameterizedTest(name = "TC-DEL-02: Delete resource {0}")
    @ValueSource(strings = {"/comments/1", "/albums/1", "/todos/1"})
    @Story("Delete other resources")
    @Severity(SeverityLevel.NORMAL)
    @Description("Deleting comments, albums and todos should also return 200 OK with an empty JSON object.")
    void deleteOtherResources(String path) {
        given()
                .spec(requestSpec)
        .when()
                .delete(path)
        .then()
                .statusCode(200)
                .spec(jsonResponseSpec)
                .body("size()", equalTo(0));
    }
}
