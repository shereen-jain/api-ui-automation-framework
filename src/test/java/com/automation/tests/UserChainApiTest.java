package com.automation.tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

// auto trigger test
public class UserChainApiTest {

    private int createdPostId;
    private int userId;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test(priority = 1)
    public void step1_CreatePostAndExtractData() {
        Response response = given()
                .header("Content-Type", "application/json")
                .body("{\"title\": \"Rest Assured Chain\", \"body\": \"Automated test\", \"userId\": 1}")
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .extract().response();

        // Extract values from Step 1 response to use in Step 2 & 3
        createdPostId = response.jsonPath().getInt("id");
        userId = response.jsonPath().getInt("userId");
    }

    @Test(priority = 2, dependsOnMethods = "step1_CreatePostAndExtractData")
    public void step2_GetUserUsingExtractedUserId() {
        given()
                .pathParam("id", userId)
                .when()
                .get("/users/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", notNullValue());
    }

    @Test(priority = 3, dependsOnMethods = "step2_GetUserUsingExtractedUserId")
    public void step3_AddCommentUsingExtractedPostId() {
        given()
                .header("Content-Type", "application/json")
                .body("{\"postId\": " + createdPostId + ", \"name\": \"Test Comment\", \"email\": \"qa@test.com\", \"body\": \"Chained comment\"}")
                .when()
                .post("/comments")
                .then()
                .statusCode(201)
                .body("postId", equalTo(createdPostId));
    }
}