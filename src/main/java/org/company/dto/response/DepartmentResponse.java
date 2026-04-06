package org.company.dto.response;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned to the client when querying {@link org.company.model.Department} resources.
 */
@Data
@NoArgsConstructor
@Schema(description = "Department details returned from the API")
public class DepartmentResponse {

    @Schema(description = "Auto-generated department identifier")
    private Long id;

    @Schema(description = "Unique human-readable department name", example = "Engineering")
    @Size(max = 100)
    private String departmentName;

    @Schema(description = "Physical or logical location", example = "Warsaw")
    @Size(max = 100)
    private String location;

    @Schema(description = "Annual budget", example = "500000.00")
    private BigDecimal budget;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime created;

    @Schema(description = "First name of the assigned manager")
    private String managerFirstName;

    @Schema(description = "Last name of the assigned manager")
    private String managerLastName;
}
