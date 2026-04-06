package org.company.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.company.model.Status;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned to the client when querying {@link org.company.model.Payable} resources.
 */
@Data
@NoArgsConstructor
@Schema(description = "Payable invoice details returned from the API")
public class PayableResponse {

    @Schema(description = "Auto-generated payable identifier")
    private Long id;

    @Schema(description = "Invoice number", example = "INV-001")
    private String invoiceNumber;

    @Schema(description = "Vendor name", example = "Dell Technologies")
    private String vendorName;

    @Schema(description = "Invoice amount", example = "5000.00")
    private BigDecimal amount;

    @Schema(description = "Payment due date")
    private LocalDateTime dueDate;

    @Schema(description = "Actual payment date (null if unpaid)")
    private LocalDateTime paymentDate;

    @Schema(description = "Invoice status")
    private Status status;

    @Schema(description = "Description or notes")
    private String description;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime created;

    @Schema(description = "ID of the owning department")
    private Long departmentId;

    @Schema(description = "Name of the owning department")
    private String departmentName;
}
