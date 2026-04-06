package org.company.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.company.assembler.DepartmentAssembler;
import org.company.cdi.Logged;
import org.company.dto.request.DepartmentRequest;
import org.company.dto.response.DepartmentResponse;
import org.company.service.DepartmentService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller exposing CRUD operations for {@link org.company.model.Department}.
 *
 * <p>Base path: {@code /api/departments}</p>
 *
 * <h3>Security policy</h3>
 * <table border="1">
 *   <tr><th>Operation</th><th>Required role(s)</th></tr>
 *   <tr><td>Create / Update / Delete</td><td>ADMIN</td></tr>
 *   <tr><td>Read</td><td>ADMIN, MANAGER, VIEWER</td></tr>
 * </table>
 *
 * <p>Every service call is intercepted by {@link org.company.cdi.AuditInterceptor}
 * via the {@link Logged} annotation on the service layer.</p>
 */
@Path("/api/departments")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Departments", description = "Create, read, update and delete company departments")
@SecurityRequirement(name = "basicAuth")
public class DepartmentController {

    private static final Logger log = Logger.getLogger(DepartmentController.class.getName());

    @Inject
    DepartmentService departmentService;

    /** Creates a new department. Requires {@code ADMIN} role. */
    @POST
    @RolesAllowed("ADMIN")
    @Operation(summary = "Create a new department (ADMIN)")
    @APIResponse(responseCode = "201", description = "Department created")
    @APIResponse(responseCode = "400", description = "Invalid payload")
    @APIResponse(responseCode = "401", description = "Unauthenticated")
    @APIResponse(responseCode = "403", description = "Forbidden – ADMIN role required")
    public Response createDepartment(@Valid DepartmentRequest request) {
        try {
            DepartmentResponse dept = departmentService.createNewDepartment(request);
            log.info("Created department: " + dept.getDepartmentName());
            return Response.status(Response.Status.CREATED).entity(dept).build();
        } catch (Exception e) {
            log.warning("createDepartment error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    /** Returns all departments. Requires any authenticated role. */
    @GET
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "List all departments")
    @APIResponse(responseCode = "200", description = "Department list returned")
    @APIResponse(responseCode = "401", description = "Unauthenticated")
    public Response getAllDepartments() {
        List<DepartmentResponse> departments = departmentService.getAllDepartments();
        log.info("List of departments: " + departments);
        return Response.ok(departments).build();
    }

    /** Returns a single department by id. Requires any authenticated role. */
    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Get department by id")
    @APIResponse(responseCode = "200", description = "Department found")
    @APIResponse(responseCode = "404", description = "Department not found")
    public Response getDepartmentById(
            @Parameter(description = "Department id") @PathParam("id") Long id) {
        org.company.model.Department dept = departmentService.findDepartmentById(id);
        if (dept == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Department with id " + id + " not found").build();
        }
        return Response.ok(DepartmentAssembler.toResponse(dept)).build();
    }

    /** Updates a department. Requires {@code ADMIN} role. */
    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Update a department (ADMIN)")
    @APIResponse(responseCode = "200", description = "Department updated")
    @APIResponse(responseCode = "404", description = "Department not found")
    @APIResponse(responseCode = "403", description = "Forbidden")
    public Response updateDepartment(
            @Parameter(description = "Department id") @PathParam("id") Long id,
            @Valid DepartmentRequest request) {
        try {
            DepartmentResponse updated = departmentService.updateDepartment(id, request);
            log.info("Updated department: " + updated);
            return Response.ok(updated).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    /** Deletes a department. Requires {@code ADMIN} role. */
    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Delete a department (ADMIN)")
    @APIResponse(responseCode = "204", description = "Department deleted")
    @APIResponse(responseCode = "404", description = "Department not found")
    @APIResponse(responseCode = "403", description = "Forbidden")
    public Response deleteDepartment(
            @Parameter(description = "Department id") @PathParam("id") Long id) {
        try {
            departmentService.removeDepartment(id);
            log.info("Department deleted: " + id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
