package org.company.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.company.dto.request.ManagerRequest;
import org.company.dto.response.ManagerResponse;
import org.company.model.Manager;
import org.company.service.ManagerService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller for {@link org.company.model.Manager} management.
 *
 * <p>Base path: {@code /api/managers}</p>
 *
 * <h3>Security policy</h3>
 * <table border="1">
 *   <tr><th>Operation</th><th>Required role(s)</th></tr>
 *   <tr><td>Create / Update / Delete</td><td>ADMIN</td></tr>
 *   <tr><td>Read</td><td>ADMIN, MANAGER, VIEWER</td></tr>
 * </table>
 */
@Path("/api/managers")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Managers", description = "Manage department managers")
@SecurityRequirement(name = "basicAuth")
public class ManagerController {

    private static final Logger log = Logger.getLogger(ManagerController.class.getName());

    @Inject
    ManagerService managerService;

    @POST
    @Path("/department/{departmentName}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Create a new manager (ADMIN)")
    @APIResponse(responseCode = "201", description = "Manager created")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Department not found")
    public Response createManager(
            @Valid ManagerRequest request,
            @Parameter(description = "Department name") @PathParam("departmentName") String departmentName) {
        try {
            ManagerResponse response = managerService.createManager(request, departmentName);
            log.info("Created manager: " + response.getFirstName() + " " + response.getLastName());
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "List all managers")
    public Response getAllManagers() {
        List<ManagerResponse> managers = managerService.getAllManagers();
        log.info("List of managers: " + managers);
        return Response.ok(managers).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Get manager by id")
    @APIResponse(responseCode = "200", description = "Manager found")
    @APIResponse(responseCode = "404", description = "Manager not found")
    public Response getManagerById(@PathParam("id") Long id) {
        Manager mgr = managerService.findManagerById(id);
        if (mgr == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Manager with id " + id + " not found").build();
        }
        ManagerResponse r = new ManagerResponse();
        r.setId(mgr.getId()); r.setFirstName(mgr.getFirstName()); r.setLastName(mgr.getLastName());
        r.setEmail(mgr.getEmail()); r.setPhone(mgr.getPhone());
        r.setHireDate(mgr.getHireDate()); r.setSalary(mgr.getSalary());
        if (mgr.getDepartment() != null) {
            r.setDepartmentId(mgr.getDepartment().getId());
            r.setDepartmentName(mgr.getDepartment().getDepartmentName());
        }
        log.info("Get manager by id: " + id);
        return Response.ok(r).build();
    }

    @PUT
    @Path("/{id}/department/{departmentName}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Update manager details (ADMIN)")
    @APIResponse(responseCode = "200", description = "Manager updated")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Manager or department not found")
    public Response updateManager(
            @PathParam("id") Long id,
            @PathParam("departmentName") String departmentName,
            @Valid ManagerRequest request) {
        try {
            return Response.ok(managerService.updateManager(request, id, departmentName)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Delete a manager (ADMIN)")
    @APIResponse(responseCode = "204", description = "Manager deleted")
    @APIResponse(responseCode = "403", description = "Forbidden")
    public Response deleteManager(@PathParam("id") Long id) {
        try {
            managerService.removeManager(id);
            log.info("Manager deleted: " + id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
