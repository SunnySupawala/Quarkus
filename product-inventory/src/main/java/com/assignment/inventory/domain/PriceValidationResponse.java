package com.assignment.inventory.domain;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceValidationResponse {
    String category;
    public boolean isValid;
    String message;
    String stockPrice;

}
