package org.company.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.company.cdi.Logged;
import jakarta.inject.Inject;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.company.assembler.ItemAssembler;
import org.company.dto.request.ItemRequest;
import org.company.dto.response.ItemResponse;
import org.company.model.Department;
import org.company.model.Item;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean managing {@link Item} lifecycle operations.
 *
 * <p><strong>Bugs fixed:</strong></p>
 * <ul>
 *   <li>{@code createItem} was persisting {@code ItemResponse} (a DTO) instead of
 *       the {@link Item} entity.</li>
 *   <li>{@code updateItem} attempted {@code em.find(ItemRequest.class, id)}.</li>
 *   <li>{@code removeItem} called {@code em.merge()} instead of {@code em.remove()}.</li>
 * </ul>
 */
@Logged
@ApplicationScoped
public class ItemService {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private DepartmentService departmentService;

    private static final Logger log = Logger.getLogger(ItemService.class.getName());

    /**
     * Persists a new {@link Item} under the specified department.
     *
     * @param request      item data; must not be {@code null}
     * @param departmentId id of the owning department
     * @return {@link ItemResponse} representing the saved entity
     * @throws NotFoundException if the department is not found
     */
    @Transactional
    public ItemResponse createItem(ItemRequest request, Long departmentId) {
        Department dept = departmentService.findDepartmentById(departmentId);
        if (dept == null) {
            throw new NotFoundException("Department with id " + departmentId + " not found");
        }
        Item item = ItemAssembler.toModel(request);
        item.setDepartment(dept);
        if (item.getCreated() == null) {
            item.setCreated(LocalDateTime.now());
        }
        em.persist(item);
        em.flush();
        log.info("Created item: " + item.getItemName() + " qty=" + item.getQuantity() + " id=" + item.getId());
        return ItemAssembler.toResponse(item);
    }

    /**
     * Updates an existing {@link Item}.
     *
     * <p><strong>Bug fixed:</strong> original attempted {@code em.find(ItemRequest.class, id)}.</p>
     *
     * @param request        updated values
     * @param id             primary key of the item to update
     * @param departmentName name of the (possibly new) owning department
     * @return {@link ItemResponse} reflecting the merged state
     * @throws BadRequestException if {@code departmentName} is blank
     * @throws NotFoundException   if item or department is not found
     */
    @Transactional
    public ItemResponse updateItem(ItemRequest request, Long id, String departmentName) {
        if (departmentName == null || departmentName.isBlank()) {
            throw new BadRequestException("Department name must not be blank");
        }
        Item existing = findItemById(id);
        if (existing == null) {
            throw new NotFoundException("Item with id " + id + " not found");
        }
        existing.setItemName(request.getItemName());
        existing.setDescription(request.getDescription());
        existing.setCategory(request.getCategory());
        existing.setPrice(request.getPrice());
        existing.setQuantity(request.getQuantity());
        existing.setReorderLevel(request.getReorderLevel());
        existing.setSupplierName(request.getSupplierName());

        Department dept = departmentService.findDepartmentByName(departmentName);
        if (dept == null) {
            throw new NotFoundException("Department '" + departmentName + "' not found");
        }
        existing.setDepartment(dept);

        Item merged = em.merge(existing);
        log.info("Updated item: " + merged.getItemName() + " id=" + merged.getId());
        return ItemAssembler.toResponse(merged);
    }

    /**
     * Returns all items.
     *
     * @return list of {@link ItemResponse} DTOs (may be empty)
     */
    public List<ItemResponse> getAllItems() {
        TypedQuery<Item> query = em.createNamedQuery("getAllItems", Item.class);
        log.info("Retrieving all items");
        return ItemAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns items matching the given name.
     *
     * @param itemName the exact item name to filter by
     * @return list of {@link ItemResponse} DTOs
     */
    public List<ItemResponse> getItemsByItemName(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return Collections.emptyList();
        }
        TypedQuery<Item> query = em.createNamedQuery("getItemsByItemName", Item.class);
        query.setParameter("itemName", itemName);
        return ItemAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns items in the given category.
     *
     * @param category the category to filter by
     * @return list of {@link ItemResponse} DTOs
     */
    public List<ItemResponse> getItemsByCategory(String category) {
        if (category == null || category.isBlank()) {
            return Collections.emptyList();
        }
        TypedQuery<Item> query = em.createNamedQuery("getItemsByItemCategory", Item.class);
        query.setParameter("category", category);
        return ItemAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns items from the given supplier.
     *
     * @param supplierName the supplier name to filter by
     * @return list of {@link ItemResponse} DTOs
     */
    public List<ItemResponse> getItemsBySupplierName(String supplierName) {
        if (supplierName == null || supplierName.isBlank()) {
            return Collections.emptyList();
        }
        TypedQuery<Item> query = em.createNamedQuery("getItemBySupplierName", Item.class);
        query.setParameter("supplierName", supplierName);
        return ItemAssembler.toResponseList(query.getResultList());
    }

    /**
     * Removes the item with the given id.
     *
     * <p><strong>Bug fixed:</strong> original called {@code em.merge()} (an update)
     * instead of {@code em.remove()} (a delete).</p>
     *
     * @param id primary key of the item to remove
     * @throws NotFoundException if no item exists with the given id
     */
    @Transactional
    public void removeItem(Long id) {
        Item item = findItemById(id);
        if (item == null) {
            throw new NotFoundException("Item with id " + id + " not found");
        }
        em.remove(em.contains(item) ? item : em.merge(item));
        log.info("Removed item id: " + id);
    }

    /**
     * Finds an item by primary key.
     *
     * @param id primary key; may be {@code null}
     * @return the {@link Item} entity, or {@code null} if not found
     */
    public Item findItemById(Long id) {
        if (id == null) {
            log.warning("findItemById called with null id");
            return null;
        }
        return em.find(Item.class, id);
    }
}
