package org.company.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.company.assembler.ItemAssembler;
import org.company.dto.request.ItemRequest;
import org.company.dto.response.ItemResponse;
import org.company.model.Item;
import org.company.service.ItemService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller for inventory {@link org.company.model.Item} management.
 *
 * <p>Base path: {@code /api/items}</p>
 *
 * <h3>Security policy</h3>
 * <table border="1">
 *   <tr><th>Operation</th><th>Required role(s)</th></tr>
 *   <tr><td>Create / Update / Delete</td><td>ADMIN, MANAGER</td></tr>
 *   <tr><td>Read</td><td>ADMIN, MANAGER, VIEWER</td></tr>
 * </table>
 */
@Path("/api/items")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Items", description = "Manage inventory items")
@SecurityRequirement(name = "basicAuth")
public class ItemController {

    private static final Logger log = Logger.getLogger(ItemController.class.getName());

    @Inject
    ItemService itemService;

    @POST
    @Path("/department/{departmentId}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Create a new item (ADMIN, MANAGER)")
    @APIResponse(responseCode = "201", description = "Item created")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Department not found")
    public Response createItem(
            @Valid ItemRequest request,
            @Parameter(description = "Department id") @PathParam("departmentId") Long departmentId) {
        try {
            ItemResponse response = itemService.createItem(request, departmentId);
            log.info("Item created: " + response);
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "List all items")
    public Response getAllItems() {
        log.info("Listing all items");
        return Response.ok(itemService.getAllItems()).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Get item by id")
    @APIResponse(responseCode = "200", description = "Item found")
    @APIResponse(responseCode = "404", description = "Item not found")
    public Response getItemById(
            @Parameter(description = "Item id") @PathParam("id") Long id) {
        Item item = itemService.findItemById(id);
        if (item == null) {
            log.info("Item not found: " + id);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Item with id " + id + " not found").build();
        }
        return Response.ok(ItemAssembler.toResponse(item)).build();
    }

    @GET
    @Path("/name/{name}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find items by name")
    public Response getItemsByName(@PathParam("name") String name) {
        log.info("Find items by name: " + name);
        return Response.ok(itemService.getItemsByItemName(name)).build();
    }

    @GET
    @Path("/category/{category}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find items by category")
    public Response getItemsByCategory(@PathParam("category") String category) {
        log.info("Find items by category: " + category);
        return Response.ok(itemService.getItemsByCategory(category)).build();
    }

    @GET
    @Path("/supplier/{supplier}")
    @RolesAllowed({"ADMIN", "MANAGER", "VIEWER"})
    @Operation(summary = "Find items by supplier name")
    public Response getItemsBySupplier(@PathParam("supplier") String supplier) {
        log.info("Find items by supplier: " + supplier);
        return Response.ok(itemService.getItemsBySupplierName(supplier)).build();
    }

    @PUT
    @Path("/{id}/department/{departmentName}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Update item details (ADMIN, MANAGER)")
    @APIResponse(responseCode = "200", description = "Item updated")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Item or department not found")
    public Response updateItem(
            @PathParam("id") Long id,
            @PathParam("departmentName") String departmentName,
            @Valid ItemRequest request) {
        try {
            log.info("Update item details: " + request);
            return Response.ok(itemService.updateItem(request, id, departmentName)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "MANAGER"})
    @Operation(summary = "Delete an item (ADMIN, MANAGER)")
    @APIResponse(responseCode = "204", description = "Item deleted")
    @APIResponse(responseCode = "403", description = "Forbidden")
    @APIResponse(responseCode = "404", description = "Item not found")
    public Response deleteItem(@PathParam("id") Long id) {
        try {
            itemService.removeItem(id);
            log.info("Item deleted: " + id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
