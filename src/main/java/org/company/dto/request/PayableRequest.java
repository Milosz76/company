package org.company.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.company.model.Status;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO carrying the data required to create or update a {@link org.company.model.Payable}.
 */
@Data
@NoArgsConstructor
@Schema(description = "Payload for creating or updating a Payable invoice")
public class PayableRequest {

    @Schema(description = "Unique invoice number", example = "INV-001")
    @NotBlank(message = "Invoice number must not be blank")
    private String invoiceNumber;

    @Schema(description = "Name of the vendor who issued this invoice", example = "Dell Technologies")
    private String vendorName;

    @Schema(description = "Total invoice amount", example = "5000.00")
    private BigDecimal amount;

    @Schema(description = "Payment due date")
    @NotNull(message = "Due date must not be null")
    private LocalDateTime dueDate;

    @Schema(description = "Date payment was actually made (null if unpaid)")
    private LocalDateTime paymentDate;

    @Schema(description = "Current invoice status", example = "PENDING")
    private Status status;

    @Schema(description = "Description or notes for this invoice")
    private String description;
}
