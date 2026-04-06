package org.company.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO carrying the data required to create or update an {@link org.company.model.Employee}.
 */
@Data
@NoArgsConstructor
@Schema(description = "Payload for creating or updating an Employee")
public class EmployeeRequest {

    @Schema(description = "Employee first name", example = "John")
    @NotBlank(message = "First name must not be blank")
    @Size(max = 50)
    private String firstName;

    @Schema(description = "Employee last name", example = "Doe")
    @NotBlank(message = "Last name must not be blank")
    @Size(max = 50)
    private String lastName;

    @Schema(description = "Employee email address", example = "john.doe@company.org")
    @Email(message = "Email must be a valid address")
    private String email;

    @Schema(description = "Contact phone number", example = "+48123456789")
    @Size(max = 20)
    private String phone;

    @Schema(description = "Date of hire")
    private LocalDateTime hireDate;

    @Schema(description = "Job title", example = "Software Engineer")
    @Size(max = 100)
    private String jobTitle;

    @Schema(description = "Monthly salary", example = "10000.00")
    private BigDecimal salary;

    @Schema(description = "Whether the employee is currently active", defaultValue = "true")
    private boolean isActive = true;
}
