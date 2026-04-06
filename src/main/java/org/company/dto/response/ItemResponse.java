package org.company.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned to the client when querying {@link org.company.model.Item} resources.
 */
@Data
@NoArgsConstructor
@Schema(description = "Item details returned from the API")
public class ItemResponse {

    @Schema(description = "Auto-generated item identifier")
    private Long id;

    @Schema(description = "Display name of the item", example = "Laptop")
    private String itemName;

    @Schema(description = "Long-form description")
    private String description;

    @Schema(description = "Product category", example = "Electronics")
    private String category;

    @Schema(description = "Unit price", example = "5000.00")
    private BigDecimal price;

    @Schema(description = "Current quantity in stock", example = "10")
    private Integer quantity;

    @Schema(description = "Reorder threshold level", example = "2")
    private Integer reorderLevel;

    @Schema(description = "Supplier name", example = "Dell")
    private String supplierName;

    @Schema(description = "Name of the owning department")
    private String departmentName;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime created;
}
