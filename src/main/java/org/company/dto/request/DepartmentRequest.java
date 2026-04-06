package org.company.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO carrying the data required to create or update a {@link org.company.model.Department}.
 */
@Data
@NoArgsConstructor
@Schema(description = "Payload for creating or updating a Department")
public class DepartmentRequest {

    @Schema(description = "Unique human-readable department name", example = "Engineering")
    @NotBlank(message = "Department name must not be blank")
    @Size(max = 100)
    private String departmentName;

    @Schema(description = "Physical or logical location", example = "Warsaw")
    @Size(max = 100)
    private String location;

    @Schema(description = "Annual budget in PLN", example = "500000.00")
    private BigDecimal budget;

    @Schema(description = "Creation timestamp (auto-populated if omitted)")
    private LocalDateTime created;

    @Schema(description = "ID of the manager responsible for this department")
    private Long managerId;
}
