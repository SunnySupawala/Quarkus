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
            if(!updatedPrice.equals(stockCache.getStock(company))){
                List<Product> productList = productService.getProductByCompany(Company.valueOf(company));
                System.out.println("product list :: "+ productList);
                List<Product> updatedProductList = productList.stream().map(s ->
                {
                    s.setStockPrice(updatedPrice);
                    return s;
                }).collect(Collectors.toList());
                System.out.println("updated product list :: "+ updatedProductList);
                productService.updateProducts(updatedProductList);
                productService.notifyStocks(updatedProductList);
            }
        }
    }
}
