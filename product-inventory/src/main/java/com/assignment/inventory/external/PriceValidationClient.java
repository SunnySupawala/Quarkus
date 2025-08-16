package com.assignment.inventory.external;

import com.assignment.inventory.domain.PriceValidationResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.math.BigDecimal;

@Path("/validate-price")
@RegisterRestClient(configKey = "price-validation-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PriceValidationClient {

    @GET
    PriceValidationResponse validatePrice(@QueryParam("category") String category,
                                          @QueryParam("price") double price);
}
