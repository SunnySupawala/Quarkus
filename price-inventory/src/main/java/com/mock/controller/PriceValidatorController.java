package com.mock.controller;

import com.mock.domain.Company;
import com.mock.domain.PriceValidationResponse;
import com.mock.domain.Product;
import com.mock.services.PriveValidatorService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PriceValidatorController {

    @Inject
    private PriveValidatorService priveValidatorService;

    @Path("validate-price")
    @GET
    public Response validatePrice(@QueryParam("category") String category,
    @QueryParam("price") Double price) {
        PriceValidationResponse response = priveValidatorService.validate(category, price);
        return Response.ok(response).build();
    }

    @GET
    @Path("get-stock-price")
    public Response validatePrice(@QueryParam("company") String company) {
        Double price = priveValidatorService.getStrockPrice(Company.valueOf(company));
        return Response.ok(price).build();
    }


}
