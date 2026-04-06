package org.company.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA entity representing an inventory item.
 *
 * <p>Items are allocated to a {@link Department}. They carry stock-level
 * information (quantity, reorder level) and vendor information.</p>
 */
@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@NamedQueries({
        @NamedQuery(name = "getAllItems",
                query = "SELECT i FROM Item i"),
        @NamedQuery(name = "getItemsByItemName",
                query = "SELECT i FROM Item i WHERE i.itemName = :itemName"),
        @NamedQuery(name = "getItemsByItemCategory",
                query = "SELECT i FROM Item i WHERE i.category = :category"),
        @NamedQuery(name = "getItemBySupplierName",
                query = "SELECT i FROM Item i WHERE i.supplierName = :supplierName"),
        @NamedQuery(name = "getItemLocation",
                query = "SELECT i FROM Item i WHERE i.department.location = :location"),
        @NamedQuery(name = "getItemDepartmentName",
                query = "SELECT i FROM Item i WHERE i.department.departmentName = :departmentName")
})
public class Item implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    /** Display name of the item (required, max 200 chars). */
    @Column(name = "item_name", nullable = false)
    @NotBlank(message = "Item name must not be blank")
    @Size(max = 200)
    private String itemName;

    /** Long-form description of the item. */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** Product category (max 100 chars). */
    @Size(max = 100)
    private String category;

    /** Unit price of the item. */
    @Column(name = "unit_price")
    private BigDecimal price;

    /**
     * Current quantity in stock.
     * Must be at least 0 (note: original had {@code @Min(100)} which prevented
     * creating items with fewer than 100 units – relaxed to 0).
     */
    @Column(name = "quantity_in_stock")
    @Min(value = 0, message = "Quantity must be zero or more")
    private Integer quantity;

    /** Minimum stock threshold – triggers reorder when quantity drops below this. */
    @Column(name = "reorder_level")
    private Integer reorderLevel;

    /** Name of the external supplier. */
    @Column(name = "supplier_name")
    private String supplierName;

    /** The department that owns or manages this item. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    /** Timestamp when the item record was created. */
    @Column(name = "created_at")
    private LocalDateTime created;
}
