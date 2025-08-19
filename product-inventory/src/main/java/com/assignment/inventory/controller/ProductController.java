package com.assignment.inventory.controller;


import com.assignment.inventory.domain.PriceValidationResponse;
import com.assignment.inventory.domain.Product;
import com.assignment.inventory.external.PriceValidationClient;
import com.assignment.inventory.service.ProductService;
import io.netty.util.internal.StringUtil;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductController {

    @Inject
    private ProductService productService;

    @Inject
    @RestClient
    private PriceValidationClient priceValidationClient;

    // CREATE
    @POST
    @Transactional
    public Uni<Response> create(Product product) {
        return priceValidationClient.validatePrice(product.getCategory().name(), product.getPrice())
                .onFailure().recoverWithItem(error -> {
                    // Fallback if service is down
                    System.err.println("Price validation failed: " + error.getMessage());
                    return new PriceValidationResponse(product.getCategory().name(), false, "Validation service unavailable", StringUtil.EMPTY_STRING);
                })
                .onItem().transform(validation -> {
                    if (!validation.isValid()) {
                        return Response.status(Response.Status.BAD_REQUEST).entity(validation).build();
                    }
                    product.persist();
                    return Response.status(Response.Status.CREATED).entity(product).build();
                });
    }

    // READ ALL
    @GET
    public Multi<Product> getAll() {
        return productService.getAllProducts();
    }

    // READ ONE
    @GET
    @Path("/{id}")
    public Uni<Product> getById(@PathParam("id") Long id) {
        return productService.getProductById(id)
                .onItem().ifNotNull().transform(updated -> updated)
                .onItem().ifNull().failWith(() -> new NotFoundException("Product not found with id: " + id));
    }

    // UPDATE
    @PUT
    @Path("/{id}")
    public Uni<Product> update(@PathParam("id") Long id, Product product) {
        return productService.updateProduct(id, product)
                .onItem().ifNotNull().transform(updated -> updated)
                .onItem().ifNull().failWith(() -> new NotFoundException("Product not found with id: " + id));
    }

    // DELETE
    @DELETE
    @Path("/{id}")
    public Uni<Response> delete(@PathParam("id") Long id) {
        return productService.deleteProduct(id)
                .replaceWith(Response.noContent().build());
    }


}
