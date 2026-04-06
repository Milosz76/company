package org.company.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned to the client when querying {@link org.company.model.Employee} resources.
 */
@Data
@NoArgsConstructor
@Schema(description = "Employee details returned from the API")
public class EmployeeResponse {

    @Schema(description = "Auto-generated employee identifier")
    private Long id;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "Email address", example = "john.doe@company.org")
    private String email;

    @Schema(description = "Phone number", example = "+48123456789")
    private String phone;

    @Schema(description = "Date of hire")
    private LocalDateTime hireDate;

    @Schema(description = "Job title", example = "Software Engineer")
    private String jobTitle;

    @Schema(description = "Monthly salary", example = "10000.00")
    private BigDecimal salary;

    @Schema(description = "Whether the employee is active")
    private boolean isActive;

    @Schema(description = "ID of the department the employee belongs to")
    private Long departmentId;

    @Schema(description = "Name of the department the employee belongs to")
    private String departmentName;

    @Schema(description = "ID of the supervising manager")
    private Long managerId;

    @Schema(description = "Full name of the supervising manager")
    private String managerName;
}
