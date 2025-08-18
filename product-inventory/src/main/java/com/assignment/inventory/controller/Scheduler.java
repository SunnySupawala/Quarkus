package com.assignment.inventory.controller;

import com.assignment.inventory.cache.StockCache;
import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.Product;
import com.assignment.inventory.external.StockPriceClient;
import com.assignment.inventory.service.ProductService;
import io.quarkus.scheduler.Scheduled;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Scheduler {

    @Inject
    private StockCache stockCache;

    @Inject
    private ProductService productService;

    @Inject
    @RestClient
    private StockPriceClient stockPriceClient;

    @Scheduled(every = "100s")
    void getStocksAndUpdateProduct(){
        List<String> listOfCampany = stockCache.getAllStocks().entrySet().stream().map(Map.Entry::getKey).collect(Collectors.toList());
        for (String company : listOfCampany) {
            Double updatedPrice = stockPriceClient.getStockPrice(Company.valueOf(company));
            System.out.println("updated Price :: "+ updatedPrice);
            if (!updatedPrice.equals(stockCache.getStock(company))) {
                productService.getProductByCompany(Company.valueOf(company))
                        .onItem().transformToUni(productList -> {
                            System.out.println("product list :: " + productList);
                            List<Product> updatedProductList = productList.stream()
                                    .peek(p -> p.setStockPrice(updatedPrice))
                                    .collect(Collectors.toList());

                            System.out.println("updated product list :: " + updatedProductList);
                            // 1️⃣ First update products
                            return productService.updateProducts(updatedProductList)
                                    // 2️⃣ Then notify after update
                                    .call(() -> productService.notifyStocks(updatedProductList));
                        })
                        .subscribe().with(
                                ignored -> System.out.println("Stock update & notify completed."),
                                failure -> System.err.println("Stock update failed: " + failure.getMessage())
                        );
            }
        }
    }
}
