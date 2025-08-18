package com.assignment.inventory.external;

import com.assignment.inventory.domain.PriceValidationResponse;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.math.BigDecimal;

@RegisterRestClient(configKey = "price-validation-api")
public interface PriceValidationClient {

    @GET
    @Path("/validate-price")
    @Retry(maxRetries = 3, delay = 500)
    @Timeout(2000)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 1000)
    @Fallback(fallbackMethod = "fallbackValidatePrice")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Uni<PriceValidationResponse> validatePrice(@QueryParam("category") String category,
                                              @QueryParam("price") double price);

    default Uni<PriceValidationResponse> fallbackValidatePrice(String category, double price) {
        return Uni.createFrom().item(new PriceValidationResponse( false, "Price validation service unavailable"));
    }
}
