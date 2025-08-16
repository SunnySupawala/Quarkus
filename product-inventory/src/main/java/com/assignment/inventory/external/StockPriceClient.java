package com.assignment.inventory.external;

import com.assignment.inventory.domain.Company;
import com.assignment.inventory.domain.PriceValidationResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/get-stock-price")
@RegisterRestClient(configKey = "stock-price-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface StockPriceClient {

    @GET
    Double getStockPrice(@QueryParam("company") Company company);
}
