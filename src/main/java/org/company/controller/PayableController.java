package org.company.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.company.dto.request.PayableRequest;
import org.company.dto.response.PayableResponse;
import org.company.model.Payable;
import org.company.model.Status;
import org.company.service.PayableService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * REST controller for accounts-payable {@link Payable} management.
 *
 * <p>Base path: {@code /api/payables}</p>
 *
 * <h3>Security policy</h3>
 * <table border="1">
 *   <tr><th>Operation</th><th>Required role(s)</th></tr>
 *   <tr><td>Create / Update / Delete</td><td>ADMIN</td></tr>
 *   <tr><td>Read</td><td>ADMIN, MANAGER, VIEWER</td></tr>
 * </table>
 */
@Path("/api/payables")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Payables", description = "Manage accounts-payable invoices")
@SecurityRequirement(name = "basicAuth")
public class PayableController {

    private static final Logger log = Logger.getLogger(PayableController.class.getName());

    @Inject
    PayableService payableService;

    @POST
    @Path("/department/{departmentName}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Create a payable invoice (ADMIN)")
    @APIResponse(responseCode = "201", description = "Payable created")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Department not found")
    public Response createPayable(
            @Valid PayableRequest request,
            @Parameter(description = "Department name") @PathParam("departmentName") String departmentName) {
        try {
            Payable entity = fromRequest(request);
            Payable saved = payableService.createPayable(entity, departmentName);
            log.info("Created payable: " + saved.getInvoiceNumber());
            return Response.status(Response.Status.CREATED).entity(toResponse(saved)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "List all payables")
    public Response getAllPayables() {
        List<PayableResponse> result = payableService.getAllPayable()
                .stream().map(this::toResponse).collect(Collectors.toList());
        log.info("List of payables: " + result);
        return Response.ok(result).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Get payable by id")
    @APIResponse(responseCode = "200", description = "Payable found")
    @APIResponse(responseCode = "404", description = "Payable not found")
    public Response getPayableById(@PathParam("id") Long id) {
        Payable p = payableService.findPayableById(id);
        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Payable with id " + id + " not found").build();
        }
        return Response.ok(toResponse(p)).build();
    }

    @GET
    @Path("/status/{status}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find payables by status")
    public Response getPayablesByStatus(@PathParam("status") String status) {
        try {
            Status s = Status.valueOf(status.toUpperCase());
            List<PayableResponse> result = payableService.getAllPayableByStatus(s)
                    .stream().map(this::toResponse).collect(Collectors.toList());
            log.info("List of payables: " + result);
            return Response.ok(result).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid status: " + status).build();
        }
    }

    @GET
    @Path("/department/{departmentName}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find payables by department name")
    public Response getPayablesByDepartment(@PathParam("departmentName") String departmentName) {
        List<PayableResponse> result = payableService.getPayableByDepartmentName(departmentName)
                .stream().map(this::toResponse).collect(Collectors.toList());
        log.info("List of payables: " + result);
        return Response.ok(result).build();
    }

    @PUT
    @Path("/{id}/department/{departmentName}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Update a payable invoice (ADMIN)")
    @APIResponse(responseCode = "200", description = "Payable updated")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Payable or department not found")
    public Response updatePayable(
            @PathParam("id") Long id,
            @PathParam("departmentName") String departmentName,
            @Valid PayableRequest request) {
        try {
            Payable updated = payableService.updatePayable(fromRequest(request), id, departmentName);
            log.info("Updated payable: " + updated);
            return Response.ok(toResponse(updated)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Delete a payable invoice (ADMIN)")
    @APIResponse(responseCode = "204", description = "Payable deleted")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Payable not found")
    public Response deletePayable(@PathParam("id") Long id) {
        try {
            payableService.removePayable(id);
            log.info("Payable deleted: " + id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    private Payable fromRequest(PayableRequest req) {
        Payable p = new Payable();
        p.setInvoiceNumber(req.getInvoiceNumber()); p.setVendorName(req.getVendorName());
        p.setAmount(req.getAmount()); p.setDueDate(req.getDueDate());
        p.setPaymentDate(req.getPaymentDate()); p.setStatus(req.getStatus());
        p.setDescription(req.getDescription());
        return p;
    }

    private PayableResponse toResponse(Payable p) {
        PayableResponse r = new PayableResponse();
        r.setId(p.getId()); r.setInvoiceNumber(p.getInvoiceNumber()); r.setVendorName(p.getVendorName());
        r.setAmount(p.getAmount()); r.setDueDate(p.getDueDate()); r.setPaymentDate(p.getPaymentDate());
        r.setStatus(p.getStatus()); r.setDescription(p.getDescription()); r.setCreated(p.getCreated());
        if (p.getDepartment() != null) {
            r.setDepartmentId(p.getDepartment().getId());
            r.setDepartmentName(p.getDepartment().getDepartmentName());
        }
        return r;
    }
}
