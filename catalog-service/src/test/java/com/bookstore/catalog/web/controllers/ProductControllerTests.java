package com.bookstore.catalog.web.controllers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

import com.bookstore.catalog.AbstractIT;
import io.restassured.http.ContentType;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

@Sql("/test-data.sql")
class ProductControllerTests extends AbstractIT {

    @Test
    void shouldReturnFirstPageByDefault() {
        given().contentType(ContentType.JSON)
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("data", hasSize(10))
                .body("totalElements", is(15))
                .body("pageNumber", is(1))
                .body("totalPages", is(2))
                .body("isFirst", is(true))
                .body("isLast", is(false))
                .body("hasNext", is(true))
                .body("hasPrevious", is(false));
    }

    @Test
    void shouldReturnRequestedPage() {
        given().contentType(ContentType.JSON)
                .queryParam("page", 2)
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("data", hasSize(5))
                .body("totalElements", is(15))
                .body("pageNumber", is(2))
                .body("totalPages", is(2))
                .body("isFirst", is(false))
                .body("isLast", is(true))
                .body("hasNext", is(false))
                .body("hasPrevious", is(true));
    }

       @Test
    void shouldGetProductByCode() {
        given().contentType(ContentType.JSON)
                .when()
                .get("/api/products/{productCode}", "P100")
                .then()
                .statusCode(200)
                .body("code", is("P100"))
                .body("name", is("The Hunger Games"))
                .body("description", is("Winning will make you famous. Losing means certain death..."))
                .body("price", is(34.0f));
    }

    @Test
    void shouldReturnNotFoundWhenProductCodeDoesNotExist() {
        String invalidCode = "INVALID_CODE";

        given().contentType(ContentType.JSON)
                .when()
                .get("/api/products/{productCode}", invalidCode)
                .then()
                .statusCode(404)
                .body("title", is("Product Not Found"))
                .body("detail", is("Product with code " + invalidCode + " not found."))
                .body("service", is("catalog-service"));
    }
}
