package com.mock.services;

import com.mock.domain.Category;
import com.mock.domain.Company;
import com.mock.domain.PriceValidationResponse;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@ApplicationScoped
public class PriveValidatorService {

    private final Random random = new Random();
    public PriceValidationResponse validate(String categoryName, double price) {
        Category category;

        try {
            category = Category.valueOf(categoryName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new PriceValidationResponse("Invalid category", Boolean.FALSE , null);
        }
        boolean isValid = price >= category.getMinPrice() && price <= category.getMaxPrice();
        String message = isValid
                ? "Price is within range"
                : String.format("Price out of range for %s. Allowed: %.2f - %.2f",
                category.name(), category.getMinPrice(), category.getMaxPrice());

        return new PriceValidationResponse(category.name(), isValid, message);
    }

    public double getStrockPrice(Company companyName){

        double stock = switch (companyName) {
            case APPLE -> random.nextDouble(100) + 51;
            case SAMSUNG -> random.nextDouble(70) + 20;
            case SONY -> random.nextDouble(50) + 10;
            case BRITANNIA_INDUSTRIES -> random.nextDouble(40) + 5;
            default -> random.nextDouble(100) + 1;
        };
        return stock;
    }

}
