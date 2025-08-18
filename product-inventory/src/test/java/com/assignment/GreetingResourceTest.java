package com.assignment;

import com.assignment.inventory.domain.Category;
import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.PriceValidationResponse;
import com.assignment.inventory.domain.Product;
import com.assignment.inventory.external.PriceValidationClient;
import com.assignment.inventory.external.StockPriceClient;
import com.assignment.inventory.service.ProductService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class GreetingResourceTest {

    @InjectMock
    private PriceValidationClient priceValidationClient;

    private Product sampleProduct;

    @Inject
    ProductService productService;

    @Test
    public void testGetAllProducts() {
        given()
                .when().get("/products")
                .then()
                .statusCode(200)
                .body("$", notNullValue()); // at least returns a JSON array (could be empty)
    }

    @Test
    public void testCreateValidProduct() {
        String json = """
                {
                    "name": "Laptop",
                    "description": "High performance laptop",
                    "category": "ELECTRONICS",
                    "price": 1203.00,
                    "company": "APPLE",
                    "quantity": 10
                }
                """;

        given()
                .contentType("application/json")
                .body(json)
                .when().post("/products")
                .then()
                .statusCode(201)
                .body("name", is("Laptop"))
                .body("company", is("APPLE"))
                .body("price", is(1203.00f)); // float match for JSON numbers
    }

    @Test
    public void testCreateInvalidProduct() {
        String json = """
                {
                    "name": "Toy Car",
                    "description": "Small toy car",
                    "category": "TOYS",
                    "price": -100,
                    "company": "LEGO",
                    "quantity": 5
                }
                """;

        given()
                .contentType("application/json")
                .body(json)
                .when().post("/products")
                .then()
                .statusCode(400) // should fail validation
                .body("valid", is(false))
                .body("message", containsString("Price validation"));
    }


    @Test
    void testValidProduct() {
        Product product = new Product();
        product.setName("Macbook");
        product.setDescription("laptop");
        product.setCompany(Company.APPLE);
        product.setPrice(1200.00);
        product.setQuantity(10);


        // Mock external response
        Mockito.when(priceValidationClient.validatePrice(Mockito.any(), Mockito.anyDouble()))
                .thenReturn(Uni.createFrom().item(new PriceValidationResponse(true, "OK")));

        productService.createProduct(product)
                .subscribe().with(p -> {
                    assert p.getName().equals("Laptop");
                });
    }

    @Test
    void testInvalidProduct() {
        Product product = new Product();
        product.setName("Macbook");
        product.setDescription("laptop");
        product.setCompany(Company.APPLE);
        product.setPrice(-1.00);
        product.setQuantity(10);

        Mockito.when(priceValidationClient.validatePrice(Mockito.any(), Mockito.anyDouble()))
                .thenReturn(Uni.createFrom().item(new PriceValidationResponse(false, "Price too low")));

        Assertions.assertThatThrownBy(() -> productService.createProduct(product).await().indefinitely())
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Invalid price");
    }

}