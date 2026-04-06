package org.company.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * JPA entity representing an accounts-payable invoice.
 *
 * <p>A {@code Payable} is linked to a {@link Department} and optionally
 * to a set of {@link Employee} records (e.g. for payroll-related invoices).</p>
 *
 * <p><strong>Bug fixes applied:</strong></p>
 * <ul>
 *   <li>Duplicate {@code @Column(name = "due_date")} on {@code paymentDate} was replaced
 *       with a distinct column {@code payment_date}.</li>
 *   <li>{@code @Digits} on a {@code LocalDateTime} field was removed (not applicable).</li>
 *   <li>{@code amount} field added to track the monetary value of the invoice.</li>
 * </ul>
 */
@Entity
@Table(name = "payable")
@Data
@NoArgsConstructor
@NamedQueries({
        @NamedQuery(name = "getAllPayable",
                query = "SELECT p FROM Payable p"),
        @NamedQuery(name = "getAllPayableByStatus",
                query = "SELECT p FROM Payable p WHERE p.status = :status"),
        @NamedQuery(name = "getInvoiceByNumber",
                query = "SELECT p FROM Payable p WHERE p.invoiceNumber = :invoiceNumber"),
        @NamedQuery(name = "getPayableByDueDate",
                query = "SELECT p FROM Payable p WHERE p.dueDate = :dueDate"),
        @NamedQuery(name = "getPayableByDepartmentName",
                query = "SELECT p FROM Payable p WHERE p.department.departmentName = :departmentName"),
        @NamedQuery(name = "getPayableByDepartmentId",
                query = "SELECT p FROM Payable p WHERE p.department.id = :id"),
        @NamedQuery(name = "getPayableByDepartmentLocation",
                query = "SELECT p FROM Payable p WHERE p.department.location = :location"),
        @NamedQuery(name = "getPayableByCreatedDate",
                query = "SELECT p FROM Payable p WHERE p.created = :created")
})
public class Payable implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payable_id")
    private Long id;

    /** Unique invoice number (required). */
    @Column(name = "invoice_number", nullable = false, unique = true)
    @NotBlank(message = "Invoice number must not be blank")
    private String invoiceNumber;

    /** Name of the vendor who issued this invoice (max 100 chars). */
    @Column(name = "vendor_name")
    @Size(max = 100)
    private String vendorName;

    /**
     * Total monetary amount of this invoice.
     * Added to track the actual financial value.
     */
    @Column(name = "amount")
    private BigDecimal amount;

    /** Date by which the invoice must be paid (required). */
    @Column(name = "due_date", nullable = false)
    @NotNull(message = "Due date must not be null")
    private LocalDateTime dueDate;

    /**
     * Actual date on which the payment was made.
     * Distinct column from {@code due_date} – originally duplicated.
     */
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    /** Current status of the invoice (PENDING, PAID, OVERDUE, CANCELLED). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    /** Additional notes or description for this invoice. */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** Timestamp when this record was created. */
    @Column(name = "created_at")
    private LocalDateTime created;

    /** The department responsible for paying this invoice. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    /** Employees associated with this payable (e.g. for payroll). */
    @OneToMany(mappedBy = "payable", fetch = FetchType.LAZY)
    private Set<Employee> employees = new HashSet<>();
}
