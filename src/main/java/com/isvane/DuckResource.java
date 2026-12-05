package com.isvane;

import com.isvane.dto.*;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/duck")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DuckResource {

    @Inject
    DuckService service;

    @POST
    @Path("/buy")
    public Response buy(
        @NotBlank(message = "X-User-ID is required")
        @HeaderParam("X-User-ID") String userId,
        @Valid DuckTransactionRequest request
    ) {
        if (isInvalidUser(userId)) {
            return missingUserResponse();
        }

        DuckTransactionResponse result = service.buy(userId.trim(), request);
        if (!result.success()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(result)
                .build();
        }
        return Response.ok(result).build();
    }

    @POST
    @Path("/sell")
    public Response sellDucks(
        @NotBlank(message = "X-User-ID is required")
        @HeaderParam("X-User-ID") String userId,
        @Valid DuckTransactionRequest request
    ) {
        if (isInvalidUser(userId)) {
            return missingUserResponse();
        }

        DuckTransactionResponse result = service.sell(userId.trim(), request);
        if (!result.success()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(result)
                .build();
        }
        return Response.ok(result).build();
    }

    @GET
    @Path("/status")
    public Response getStatus(@HeaderParam("X-User-ID") String userId) {
        if (isInvalidUser(userId)) {
            return missingUserResponse();
        }

        String cleanUser = userId.trim();
        DuckTransactionResponse response = DuckTransactionResponse.ok(
            "Current duck count fetched successfully",
            service.getUserDucks(cleanUser),
            service.getStoreDucks()
        );
        return Response.ok(response).build();
    }

    private boolean isInvalidUser(String userId) {
        return userId == null || userId.isBlank();
    }

    private Response missingUserResponse() {
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(
                DuckTransactionResponse.error(
                    "X-User-Id header is required",
                    0,
                    service.getStoreDucks()
                )
            )
            .build();
    }
}
