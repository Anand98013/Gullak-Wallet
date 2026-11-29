package com.gullak.wallet.resource;

import com.gullak.wallet.dto.AccountResponse;
import com.gullak.wallet.dto.AccountStatementResponse;
import com.gullak.wallet.dto.AuthenticatedUser;
import com.gullak.wallet.dto.CreateAccountRequest;
import com.gullak.wallet.service.AccountService;
import com.gullak.wallet.service.AccountStatementService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@Path("/accounts")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class AccountResource {

    @Inject
    AccountService accountService;

    @Inject
    AccountStatementService accountStatementService;

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    JsonWebToken jwt;

    @POST
    @RolesAllowed("customer")
    public Response createAccount(@Valid CreateAccountRequest request) {

        String username = jwt.getClaim("username");

        AccountResponse response =
                accountService.createAccount(request, username);

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
    }

    @GET
    @Path("/{accountId}")
    @RolesAllowed({"customer", "admin"})
    public Response getAccountById(@PathParam("accountId") Long accountId) {

        String username = jwt.getClaim("username");

        boolean isAdmin = securityIdentity.hasRole("admin");

        AccountResponse response = accountService.getAccountById(
                accountId, username, isAdmin
        );

        if (response == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(response).build();
    }

    @GET
    @Path("/{accountNumber}/statement")
    @RolesAllowed({"customer", "admin"})
    public Response getAccountStatement(
            @PathParam("accountNumber") String accountNumber) {

        String userId = jwt.getClaim("userId");
        String username = jwt.getClaim("username");

        String role = securityIdentity.hasRole("admin")
                ? "admin"
                : "customer";

        AuthenticatedUser user =
                new AuthenticatedUser(userId, username, role);

        List<AccountStatementResponse> statement =
                accountStatementService.getAccountStatement(
                        accountNumber, user);

        return Response.ok(statement).build();
    }
}