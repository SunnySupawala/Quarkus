package com.mock.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class Product {

    @NotBlank(message = "Name cannot be blank")
    private String name;
    private String description;
    private Category category;
    private String company;
    private String productName;
    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0")
    private Double price;
    private int quantity;
    private Instant createdAt;
    private Instant updatedAt;
}
