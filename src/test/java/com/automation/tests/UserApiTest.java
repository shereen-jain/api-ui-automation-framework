package com.automation.tests;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserApiTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";  // Base URL for the API
    }

    @Test
    public void testGetSinglePost() {
        given()
                .header("Accept", "application/json")     // Expect JSON response
                .when()
                .get("/posts/1")                                           // GET reads post with ID 1
                .then()
                .statusCode(200)                                // Verify HTTP 200 OK
                .body("id", equalTo(1))                            // Verify post ID is 1
                .body("userId", equalTo(1))                       // Verify userId is 1
                .body("title", notNullValue());                          // Verify title is not null
    }

    @Test
    public void testCreatePost() {
        String requestBody = """
                {
                    "title": "API Automation",
                    "body": "Testing POST with Rest Assured",
                    "userId": 1
                }
                """;

        given()
                .header("Content-Type", "application/json")   // Send payload as JSON
                .body(requestBody)                                         // Attach JSON body
                .when()
                .post("/posts")                                            // POST creates a new post
                .then()
                .statusCode(201)                               // Verify HTTP 201 Created
                .body("title", equalTo("API Automation"))          // Verify created title matches
                .body("id", notNullValue());                               // Verify new post ID is generated
    }

    @Test
    public void testUpdatePost() {
        String updatedBody = """
                {
                    "id": 1,
                    "title": "Updated API Automation",
                    "body": "Testing PUT with Rest Assured",
                    "userId": 1
                }
                """;

        given()
                .header("Content-Type", "application/json")        // Send payload as JSON
                .body(updatedBody)                                         // Attach updated JSON body
                .when()
                .put("/posts/1")                                           // PUT updates existing post ID 1
                .then()
                .statusCode(200)                                        // Verify HTTP 200 OK
                .body("id", equalTo(1))                                    // Verify updated post ID is still 1
                .body("title", equalTo("Updated API Automation"));         // Verify title was updated
    }
}