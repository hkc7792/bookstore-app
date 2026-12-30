package com.bookstore.order.web.controllers;

import com.bookstore.order.TestcontainersConfiguration;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;

import java.util.TimeZone;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class OrderControllerTests {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        String payload =
                """
                {
                    "customer": {
                        "name": "Siva",
                        "email": "siva@gmail.com",
                        "phone": "999999999"
                    },
                    "deliveryAddress": {
                        "addressLine1": "HNO 123",
                        "addressLine2": "KPHB",
                        "city": "Hyderabad",
                        "state": "Telangana",
                        "zipCode": "500072",
                        "country": "India"
                    },
                    "items": [
                        {
                            "code": "P100",
                            "name": "The Hunger Games",
                            "price": 34.0,
                            "quantity": 1
                        }
                    ]
                }
                """;

        given().contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("orderNumber", notNullValue());
    }

    @Test
    void shouldReturnBadRequestWhenMandatoryDataIsMissing() {
        String payload =
                """
                {
                    "customer": {
                        "name": "",
                        "email": "invalid-email",
                        "phone": ""
                    }
                }
                """;

        given().contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }
}
