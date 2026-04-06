package org.company.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned to the client when querying {@link org.company.model.Manager} resources.
 */
@Data
@NoArgsConstructor
@Schema(description = "Manager details returned from the API")
public class ManagerResponse {

    @Schema(description = "Auto-generated manager identifier")
    private Long id;

    @Schema(description = "First name", example = "Alice")
    private String firstName;

    @Schema(description = "Last name", example = "Smith")
    private String lastName;

    @Schema(description = "Email address", example = "alice.smith@company.org")
    private String email;

    @Schema(description = "Phone number", example = "+48100000001")
    private String phone;

    @Schema(description = "Date of hire")
    private LocalDateTime hireDate;

    @Schema(description = "Monthly salary", example = "15000.00")
    private BigDecimal salary;

    @Schema(description = "ID of the managed department")
    private Long departmentId;

    @Schema(description = "Name of the managed department")
    private String departmentName;
}
