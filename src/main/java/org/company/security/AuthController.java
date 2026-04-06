package org.company.security;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.company.model.AppUser;
import org.company.model.Role;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeIn;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * REST controller handling user registration and account management.
 *
 * <p>Base path: {@code /api/auth}</p>
 *
 * <h3>Security scheme</h3>
 * <p>The API uses HTTP Basic Authentication.  The {@link SecurityScheme}
 * annotation on this class registers the scheme in the OpenAPI / Swagger UI
 * so the "Authorize" button appears in the UI.</p>
 *
 * <h3>Endpoints</h3>
 * <ul>
 *   <li>{@code POST /api/auth/register} – open to everyone ({@link PermitAll})</li>
 *   <li>{@code GET  /api/auth/users}    – ADMIN only</li>
 *   <li>{@code PUT  /api/auth/password} – authenticated users (any role)</li>
 *   <li>{@code PUT  /api/auth/active}   – ADMIN only</li>
 *   <li>{@code DELETE /api/auth/{username}} – ADMIN only</li>
 * </ul>
 */
@Path("/api/auth")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Auth", description = "User registration and account management")
@SecurityScheme(
        securitySchemeName = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic",
        in = SecuritySchemeIn.HEADER,
        description = "HTTP Basic Authentication – use your username and BCrypt-compatible password"
)
public class AuthController {

    private static final Logger log = Logger.getLogger(AuthController.class.getName());

    @Inject
    AuthService authService;

    // ------------------------------------------------------------------
    // Registration – open to all
    // ------------------------------------------------------------------

    /**
     * Registers a new user account.
     *
     * <p>This endpoint is {@link PermitAll}: anyone (including unauthenticated
     * clients) may self-register with the {@code VIEWER} role.  An ADMIN must
     * call this endpoint to grant elevated roles.</p>
     *
     * @param req the registration payload
     * @return {@code 201 Created} with the new user summary
     */
    @POST
    @Path("/register")
    @PermitAll
    @Operation(summary = "Register a new user account (VIEWER role)")
    @APIResponse(responseCode = "201", description = "User registered")
    @APIResponse(responseCode = "400", description = "Username already taken or invalid payload")
    public Response register(@Valid RegisterRequest req) {
        try {
            AppUser user = authService.register(req.getUsername(), req.getPassword(), Role.VIEWER);
            log.info("Registration: " + user.getUsername());
            return Response.status(Response.Status.CREATED)
                    .entity(toSummary(user)).build();
        } catch (BadRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    /**
     * Registers a new user with a specific role.
     * Only ADMIN may call this endpoint.
     *
     * @param req  the registration payload (includes desired role)
     * @return {@code 201 Created}
     */
    @POST
    @Path("/register/admin")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Register a user with a specific role (ADMIN only)")
    @APIResponse(responseCode = "201", description = "User registered")
    @APIResponse(responseCode = "400", description = "Username taken or bad payload")
    @APIResponse(responseCode = "403", description = "Caller is not ADMIN")
    public Response registerWithRole(@Valid AdminRegisterRequest req) {
        try {
            Role role = Role.valueOf(req.getRole().toUpperCase());
            AppUser user = authService.register(req.getUsername(), req.getPassword(), role);
            return Response.status(Response.Status.CREATED).entity(toSummary(user)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid role: " + e.getMessage()).build();
        } catch (BadRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // ------------------------------------------------------------------
    // User management – ADMIN only
    // ------------------------------------------------------------------

    /**
     * Lists all registered user accounts (ADMIN only).
     *
     * @return {@code 200 OK} with list of user summaries
     */
    @GET
    @Path("/users")
    @RolesAllowed("ADMIN")
    @Operation(summary = "List all users (ADMIN only)")
    @APIResponse(responseCode = "200", description = "User list returned")
    @APIResponse(responseCode = "403", description = "Caller is not ADMIN")
    public Response listUsers() {
        List<UserSummary> users = authService.findAll().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
        return Response.ok(users).build();
    }

    /**
     * Enables or disables a user account (ADMIN only).
     *
     * @param username the target account
     * @param active   {@code true} to enable, {@code false} to disable
     * @return {@code 204 No Content}
     */
    @PUT
    @Path("/active/{username}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Enable or disable a user account (ADMIN only)")
    @APIResponse(responseCode = "204", description = "Account status updated")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response setActive(@PathParam("username") String username,
                              @QueryParam("active") boolean active) {
        try {
            authService.setActive(username, active);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    /**
     * Deletes a user account permanently (ADMIN only).
     *
     * @param username the account to delete
     * @return {@code 204 No Content}
     */
    @DELETE
    @Path("/{username}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Delete a user account (ADMIN only)")
    @APIResponse(responseCode = "204", description = "User deleted")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response deleteUser(@PathParam("username") String username) {
        try {
            authService.deleteUser(username);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // ------------------------------------------------------------------
    // Password change – any authenticated user
    // ------------------------------------------------------------------

    /**
     * Changes the calling user's own password.
     * Any authenticated user may call this endpoint.
     *
     * @param req payload with username and new password
     * @return {@code 204 No Content}
     */
    @PUT
    @Path("/password")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Change your own password")
    @APIResponse(responseCode = "204", description = "Password updated")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response changePassword(@Valid ChangePasswordRequest req) {
        try {
            authService.changePassword(req.getUsername(), req.getNewPassword());
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // ------------------------------------------------------------------
    // Private helpers & nested DTO classes
    // ------------------------------------------------------------------

    private UserSummary toSummary(AppUser u) {
        return new UserSummary(u.getId(), u.getUsername(), u.getRoles(), u.isActive());
    }

    /** Inbound DTO for self-registration. */
    @Data @NoArgsConstructor
    public static class RegisterRequest {
        @NotBlank(message = "Username must not be blank")
        private String username;
        @NotBlank(message = "Password must not be blank")
        private String password;
    }

    /** Inbound DTO for admin-controlled registration. */
    @Data @NoArgsConstructor
    public static class AdminRegisterRequest {
        @NotBlank private String username;
        @NotBlank private String password;
        @NotBlank private String role;   // "ADMIN" | "MANAGER" | "VIEWER"
    }

    /** Inbound DTO for password change. */
    @Data @NoArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank private String username;
        @NotBlank private String newPassword;
    }

    /** Outbound summary – never exposes the hashed password. */
    public record UserSummary(Long id, String username, String roles, boolean active) {}
}
