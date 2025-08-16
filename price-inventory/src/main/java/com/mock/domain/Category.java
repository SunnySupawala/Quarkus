package com.mock.domain;

public enum Category {
    ELECTRONICS(1000.00, 50000.00),
    CLOTHING(100.00, 5000.00),
    GROCERY(10, 500);



    private final double minPrice;
    private final double maxPrice;

    Category(double minPrice, double maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public double getMinPrice() {
        return minPrice;
    }

    public double getMaxPrice() {
        return maxPrice;
    }


}
