package com.lab.api.base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.lessThan;

/**
 * Shared set-up used by every test class.
 *
 * Think of this as the "settings page" for all tests: where the API lives,
 * what kind of data we send, and the checks that apply to every answer.
 */
public abstract class BaseTest {

    /** Address of the API under test. Can be overridden: mvn test -Dbase.url=... */
    protected static final String BASE_URL =
            System.getProperty("base.url", "https://jsonplaceholder.typicode.com");

    /**
     * Every answer must arrive within this many milliseconds (basic performance check).
     * 10 seconds suits a free public API reached over the internet, where speed varies
     * from day to day. Can be overridden: mvn test -Dmax.response.ms=5000
     */
    protected static final long MAX_RESPONSE_TIME_MS =
            Long.parseLong(System.getProperty("max.response.ms", "10000"));

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification jsonResponseSpec;

    private static boolean warmedUp = false;

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = BASE_URL;

        // Reuse one HTTP client (and its open connection) for all requests,
        // instead of opening a brand-new secure connection for every test.
        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig().reuseHttpClientInstance());
        RestAssured.config = config;

        // Print request + response details in the console only when a check fails
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);

        requestSpec = new RequestSpecBuilder()
                .setConfig(config)
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured()) // attach request/response to the Allure report
                .build();

        // Checks shared by every successful JSON answer
        jsonResponseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectHeader("Content-Type", allOf(
                        containsString("application/json"),
                        containsStringIgnoringCase("charset=utf-8")))
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS))
                .build();

        warmUp();
    }

    /**
     * The very first request of a run is slow: the JVM has to look up the address (DNS),
     * set up HTTPS and load the HTTP libraries. That can take several seconds, especially
     * in a fresh Docker container. We send one untimed request first, so the response-time
     * checks measure the API itself, not this one-off set-up cost.
     */
    private static synchronized void warmUp() {
        if (warmedUp) {
            return;
        }
        try {
            RestAssured.given().spec(requestSpec).get("/posts/1");
        } catch (Exception ignored) {
            // If the API is unreachable, the real tests will fail and report why.
        }
        warmedUp = true;
    }
}