package org.company.assembler;

import org.company.dto.request.ItemRequest;
import org.company.dto.response.ItemResponse;
import org.company.model.Item;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Stateless utility class that converts between {@link Item} entities,
 * {@link ItemRequest} DTOs and {@link ItemResponse} DTOs.
 *
 * <p><strong>Bug fixed:</strong> the original called
 * {@code item.setDepartment(request.setDepartmentName(...))} which used
 * a DTO setter as a repository lookup – invalid design that also caused
 * a CDI injection failure. Department resolution is now the service's
 * responsibility; this assembler only maps scalar fields.</p>
 */
public class ItemAssembler {

    private ItemAssembler() {
    }

    /**
     * Maps an {@link ItemRequest} onto a new (un-persisted) {@link Item} entity.
     *
     * @param request the incoming request DTO; must not be {@code null}
     * @return a transient {@link Item} with scalar fields populated
     */
    public static Item toModel(ItemRequest request) {
        Item item = new Item();
        item.setItemName(request.getItemName());
        item.setDescription(request.getDescription());
        item.setCategory(request.getCategory());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
        item.setReorderLevel(request.getReorderLevel());
        item.setSupplierName(request.getSupplierName());
        item.setCreated(request.getCreated() != null ? request.getCreated() : LocalDateTime.now());
        // Department is set by the service after entity lookup
        return item;
    }

    /**
     * Maps a persisted {@link Item} entity onto an {@link ItemResponse} DTO.
     *
     * @param item the entity to convert; must not be {@code null}
     * @return a {@link ItemResponse} populated from the entity
     */
    public static ItemResponse toResponse(Item item) {
        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setItemName(item.getItemName());
        response.setDescription(item.getDescription());
        response.setCategory(item.getCategory());
        response.setPrice(item.getPrice());
        response.setQuantity(item.getQuantity());
        response.setReorderLevel(item.getReorderLevel());
        response.setSupplierName(item.getSupplierName());
        response.setCreated(item.getCreated());
        if (item.getDepartment() != null) {
            response.setDepartmentName(item.getDepartment().getDepartmentName());
        }
        return response;
    }

    /**
     * Converts a list of {@link Item} entities to a list of {@link ItemResponse} DTOs.
     *
     * @param items source list; must not be {@code null}
     * @return list of response DTOs (same order as input)
     */
    public static List<ItemResponse> toResponseList(List<Item> items) {
        return items.stream()
                .map(ItemAssembler::toResponse)
                .collect(Collectors.toList());
    }
}
