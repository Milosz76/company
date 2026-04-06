package org.company.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.company.assembler.EmployeeAssembler;
import org.company.dto.request.EmployeeRequest;
import org.company.dto.response.EmployeeResponse;
import org.company.model.Employee;
import org.company.service.EmployeeService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller exposing CRUD operations for {@link org.company.model.Employee}.
 *
 * <p>Base path: {@code /api/employees}</p>
 *
 * <h3>Security policy</h3>
 * <table border="1">
 *   <tr><th>Operation</th><th>Required role(s)</th></tr>
 *   <tr><td>Create / Update / Delete</td><td>ADMIN, MANAGER</td></tr>
 *   <tr><td>Read</td><td>ADMIN, MANAGER, VIEWER</td></tr>
 * </table>
 */
@Path("/api/employees")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Employees", description = "Manage company employees")
@SecurityRequirement(name = "basicAuth")
public class EmployeeController {

    private static final Logger log = Logger.getLogger(EmployeeController.class.getName());

    @Inject
    EmployeeService employeeService;

    /** Creates an employee. Requires {@code ADMIN} or {@code MANAGER} role. */
    @POST
    @Path("/department/{departmentId}/manager/{managerId}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Create a new employee (ADMIN, MANAGER)")
    @APIResponse(responseCode = "201", description = "Employee created")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Department or manager not found")
    public Response createEmployee(
            @Valid EmployeeRequest request,
            @Parameter(description = "Department id") @PathParam("departmentId") Long departmentId,
            @Parameter(description = "Manager id (0 = none)") @PathParam("managerId") Long managerId) {
        try {
            Long mgrId = (managerId != null && managerId == 0) ? null : managerId;
            EmployeeResponse response = employeeService.createEmployee(request, departmentId, mgrId);
            log.info("Created employee: " + response.getFirstName() + " " + response.getLastName());
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    /** Returns all employees. Requires any authenticated role. */
    @GET
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "List all employees")
    @APIResponse(responseCode = "200", description = "Employee list returned")
    public Response getAllEmployees() {
        List<EmployeeResponse> employees = employeeService.getAllEmployees();
        log.info("Employee list returned: " + employees.toString());
        return Response.ok(employees).build();
    }

    /** Returns a single employee by id. Requires any authenticated role. */
    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Get employee by id")
    @APIResponse(responseCode = "200", description = "Employee found")
    @APIResponse(responseCode = "404", description = "Employee not found")
    public Response findEmployeeById(
            @Parameter(description = "Employee id") @PathParam("id") Long id) {
        Employee emp = employeeService.findEmployeeById(id);
        if (emp == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Employee with id " + id + " not found").build();
        }
        log.info("Found employee with id: " + id);
        return Response.ok(EmployeeAssembler.toResponse(emp)).build();
    }

    /** Filters employees by job title. Requires any authenticated role. */
    @GET
    @Path("/jobtitle/{jobTitle}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find employees by job title")
    public Response getEmployeeByJobTitle(
            @Parameter(description = "Job title") @PathParam("jobTitle") String jobTitle) {
        log.info("Found employee by job title: " + jobTitle);
        return Response.ok(employeeService.getEmployeeByJobTitle(jobTitle)).build();
    }

    /** Filters employees by department name. Requires any authenticated role. */
    @GET
    @Path("/department/{name}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find employees by department name")
    public Response getEmployeeByDepartment(
            @Parameter(description = "Department name") @PathParam("name") String name) {
        log.info("Found employee by department name: " + name);
        return Response.ok(employeeService.getEmployeeByDepartmentName(name)).build();
    }

    /** Filters employees by manager name. Requires any authenticated role. */
    @GET
    @Path("/manager/{firstName}/{lastName}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find employees by manager name")
    public Response getEmployeeByManagerName(
            @Parameter(description = "Manager's first name") @PathParam("firstName") String firstName,
            @Parameter(description = "Manager's last name")  @PathParam("lastName")  String lastName) {
        log.info("Found employee by manager name: " + firstName + " " + lastName);
        return Response.ok(
                employeeService.getEmployeeByManagerFirstAndLastName(firstName, lastName)).build();
    }

    /** Updates an employee. Requires {@code ADMIN} or {@code MANAGER} role. */
    @PUT
    @Path("/{employeeId}/department/{departmentId}/manager/{managerId}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Update employee details (ADMIN, MANAGER)")
    @APIResponse(responseCode = "200", description = "Employee updated")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Entity not found")
    public Response updateEmployee(
            @Parameter(description = "Employee id")   @PathParam("employeeId")   Long employeeId,
            @Parameter(description = "Department id") @PathParam("departmentId") Long departmentId,
            @Parameter(description = "Manager id")    @PathParam("managerId")    Long managerId,
            @Valid EmployeeRequest request) {
        try {
            Long mgrId = (managerId != null && managerId == 0) ? null : managerId;
            EmployeeResponse updated =
                    employeeService.updateEmployeeDetails(request, employeeId, departmentId, mgrId);
            log.info("Employee details updated: " + updated);
            return Response.ok(updated).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    /** Deletes an employee. Requires {@code ADMIN} or {@code MANAGER} role. */
    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Delete an employee (ADMIN, MANAGER)")
    @APIResponse(responseCode = "204", description = "Employee deleted")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Employee not found")
    public Response deleteEmployee(
            @Parameter(description = "Employee id") @PathParam("id") Long id) {
        try {
            employeeService.removeEmployee(id);
            log.info("Employee deleted: " + id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
