package com.assignment.inventory.service;

import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.Product;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class ProductService {

    @Transactional
    public Product createProduct(Product product) {
        product.persist();
        return product;
    }

    public List<Product> getAllProducts() {
        return Product.listAll();
    }

    public Product getProductById(Long id) {
        return Product.findById(id);
    }

    public List<Product> getProductByCompany(Company company) {
        return Product.find("company", company).list();
    }

    @Transactional
    public Product updateProduct(Long id, Product updated) {
        Product existing = Product.findById(id);
        if (existing == null) {
            return null; // not found
        }
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setQuantity(updated.getQuantity());
        existing.setCompany(updated.getCompany());
        return existing;

    }

    @Transactional
    public void updateProducts(List<Product> products) {
        products.forEach(p -> {
            if (p.id != null) {
                Product.getEntityManager().merge(p);
            } else {
                p.persist();
            }
        });
    }

    @Transactional
    public boolean deleteProduct(Long id) {
        return Product.deleteById(id);
    }

    public void notifyStocks(List<Product> updatedProducts){
        updatedProducts.forEach(s ->
                System.out.println("Stock Price updated for company "+s.getCompany().name() +" :: "+ s.getStockPrice()));
    }
}
