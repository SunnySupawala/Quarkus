package com.assignment;

import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.Product;
import com.assignment.inventory.external.PriceValidationClient;
import com.assignment.inventory.external.StockPriceClient;
import com.assignment.inventory.service.ProductService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class GreetingResourceTest {

    @InjectMock
    private PriceValidationClient priceValidationClient;

    private Product sampleProduct;

    @Inject
    ProductService productService;

    @Test
    void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello RESTEasy"));
    }

    @Test
    public void testGetAllProducts() {
        RestAssured.given()
                .when().get("/products")
                .then()
                .statusCode(200);
    }

    @Test
    public void testCreateProduct() {
        String json = """
                {
                    "name": "Laptop",
                    "description": "High performance laptop",
                    "category" : "ELECTRONICS",
                    "price": 1203.00,
                    "company": "APPLE",
                    "quantity": 10
                }
                """;

        RestAssured.given()
                .contentType("application/json")
                .body(json)
                .when().post("/products")
                .then()
                .statusCode(201)
                .body("name", is("iPhone"));
    }




}