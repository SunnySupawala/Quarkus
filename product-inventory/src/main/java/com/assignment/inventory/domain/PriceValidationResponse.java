package com.assignment.inventory.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceValidationResponse {
    String category;
    public boolean isValid;
    String message;

    public PriceValidationResponse(boolean isValid, String message) {
        this.isValid = isValid;
        this.message = message;
    }

    String stockPrice;



}
