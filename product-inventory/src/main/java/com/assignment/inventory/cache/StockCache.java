package com.assignment.inventory.cache;

import com.assignment.inventory.domain.Company;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@ApplicationScoped
public class StockCache {

    private final Map<String, Double> stockMap = new HashMap<>();
    private final Random random = new Random();
    @PostConstruct
    public void init() {
        // Initialize stock for predefined products
        stockMap.put(Company.APPLE.name(), random.nextDouble(100) + 1);
        stockMap.put(Company.LG.name(), random.nextDouble(100) + 1);
        stockMap.put(Company.SAMSUNG.name(), random.nextDouble(100) + 1);
        stockMap.put(Company.BRITANNIA_INDUSTRIES.name(), random.nextDouble(100) + 1);

        System.out.println("Initial Stock Map: " + stockMap);
    }

    public Double getStock(String productName) {
        return stockMap.get(productName);
    }

    public void updateStock(String productName, Double newStock) {
        stockMap.put(productName, newStock);
    }

    public Map<String, Double> getAllStocks() {
        return stockMap;
    }
}
