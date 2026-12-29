package com.bookstore.order;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

class OrderServiceApplicationTests extends AbstractIT {

    @Test
    void contextLoads() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/actuator/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }
}

