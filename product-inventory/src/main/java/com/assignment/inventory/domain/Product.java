package com.assignment.inventory.domain;

import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
public class Product extends PanacheEntity {

    @NotBlank(message = "Name cannot be blank")
    private String name;
    private String description;
    private Category category;
    @Enumerated(EnumType.STRING)
    private Company company;
    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0")
    private Double price;
    private int quantity;
    private double stockPrice;
    private Instant createdAt;
    private Instant updatedAt;

}
