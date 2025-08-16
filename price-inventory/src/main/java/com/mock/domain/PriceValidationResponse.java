package com.mock.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PriceValidationResponse {

    String category;
    Boolean isValid;
    String message;
}
