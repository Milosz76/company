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
 * DTO carrying the data required to create or update a {@link org.company.model.Manager}.
 */
@Data
@NoArgsConstructor
@Schema(description = "Payload for creating or updating a Manager")
public class ManagerRequest {

    @Schema(description = "Manager's first name", example = "Alice")
    @NotBlank(message = "First name must not be blank")
    @Size(max = 50)
    private String firstName;

    @Schema(description = "Manager's last name", example = "Smith")
    @NotBlank(message = "Last name must not be blank")
    @Size(max = 50)
    private String lastName;

    @Schema(description = "Manager's email address", example = "alice.smith@company.org")
    @Email(message = "Email must be a valid address")
    @Size(max = 100)
    private String email;

    @Schema(description = "Contact phone number", example = "+48100000001")
    @Size(max = 20)
    private String phone;

    @Schema(description = "Date of hire")
    private LocalDateTime hireDate;

    @Schema(description = "Monthly salary", example = "15000.00")
    private BigDecimal salary;
}
