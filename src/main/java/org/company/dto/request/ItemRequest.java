package org.company.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO carrying the data required to create or update an {@link org.company.model.Item}.
 *
 * <p><strong>Bug fix:</strong> original class injected {@code DepartmentService}
 * via {@code @Inject} directly into a plain DTO (not a CDI bean), causing a
 * runtime injection failure. The service call has been moved to
 * {@link org.company.service.ItemService} where it belongs.</p>
 */
@Data
@NoArgsConstructor
@Schema(description = "Payload for creating or updating an Item")
public class ItemRequest {

    @Schema(description = "Display name of the item", example = "Laptop")
    @NotBlank(message = "Item name must not be blank")
    @Size(max = 200)
    private String itemName;

    @Schema(description = "Long-form description of the item")
    private String description;

    @Schema(description = "Product category", example = "Electronics")
    @Size(max = 100)
    private String category;

    @Schema(description = "Unit price", example = "5000.00")
    private BigDecimal price;

    @Schema(description = "Current stock quantity", example = "10")
    @Min(value = 0, message = "Quantity must be zero or more")
    private Integer quantity;

    @Schema(description = "Reorder threshold level", example = "2")
    private Integer reorderLevel;

    @Schema(description = "Supplier name", example = "Dell")
    private String supplierName;

    @Schema(description = "Name of the owning department", example = "Engineering")
    private String departmentName;

    @Schema(description = "Creation timestamp (auto-populated if omitted)")
    private LocalDateTime created;
}
