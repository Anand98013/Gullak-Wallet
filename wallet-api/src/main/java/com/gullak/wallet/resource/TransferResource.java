package com.gullak.wallet.resource;

import com.gullak.wallet.dto.*;
import com.gullak.wallet.service.TransferAuditService;
import com.gullak.wallet.service.TransferService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/transfers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TransferResource {

    @Inject
    TransferService transferService;

    @Inject
    TransferAuditService transferAuditService;

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    JsonWebToken jwt;

    @POST
    @RolesAllowed("customer")
    public Response transfer(@Valid TransferRequest request) {

        String userId = jwt.getClaim("userId");
        String username = jwt.getClaim("username");

        AuthenticatedUser user = new AuthenticatedUser(
                userId,
                username,
                "customer"
        );

        try {
            TransferResponse response =
                    transferService.transfer(request, user);

            return Response.ok(response).build();
        }
        catch (WebApplicationException e){
            String reason = e.getResponse().getEntity() instanceof String message ? message : e.getMessage();
            transferAuditService.recordFailure(request, reason);
            throw e;
        }
    }
}