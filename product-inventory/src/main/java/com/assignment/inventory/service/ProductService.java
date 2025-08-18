package com.assignment.inventory.service;

import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.Product;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class ProductService {

    @WithTransaction
    public Uni<Product> createProduct(Product product) {
        return product.persist();

    }

    public Uni<List<Product>> getAllProducts() {
        return Product.listAll();
    }

    public Uni<Product> getProductById(Long id) {
        return Product.findById(id);
    }

    public Uni<List<Product>> getProductByCompany(Company company) {
        return Product.find("company", company).list();
    }

    @WithTransaction
    public Uni<Product> updateProduct(Long id, Product updated) {
        return Product.<Product>findById(id)
                .onItem().ifNotNull().transformToUni(existing -> {
                    existing.setName(updated.getName());
                    existing.setDescription(updated.getDescription());
                    existing.setPrice(updated.getPrice());
                    existing.setQuantity(updated.getQuantity());
                    existing.setCompany(updated.getCompany());
                    return existing.persistAndFlush()
                            .replaceWith(existing); // return the updated entity
                })
                .onItem().ifNull().continueWith(() -> null);
    }

    @WithTransaction
    public Uni<List<Product>> updateProducts(List<Product> products) {
        return Multi.createFrom().iterable(products)
                .onItem().transformToUniAndMerge(p -> {
                    if (p.id != null) {
                        return Product.<Product>findById(p.id)
                                .onItem().ifNotNull().transformToUni(existing -> {
                                    existing.setName(p.getName());
                                    existing.setDescription(p.getDescription());
                                    existing.setPrice(p.getPrice());
                                    existing.setQuantity(p.getQuantity());
                                    existing.setCompany(p.getCompany());
                                    return existing.persistAndFlush()
                                            .replaceWith(existing);
                                });
                    } else {
                        return p.persistAndFlush().replaceWith(p);
                    }
                })
                .collect().asList();
    }

    @Transactional
    public Uni<Boolean> deleteProduct(Long id) {
        return Product.deleteById(id);
    }

    public Uni<Void> notifyStocks(List<Product> updatedProducts){
        return Uni.createFrom().voidItem()
                .invoke(() -> {
                    updatedProducts.forEach(s ->
                            System.out.println("Stock Price updated for company "
                                    + s.getCompany().name() + " :: " + s.getStockPrice()));
                });
    }
}
