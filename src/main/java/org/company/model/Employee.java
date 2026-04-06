package org.company.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA entity representing an employee.
 *
 * <p>An {@code Employee} belongs to a {@link Department}, reports to a
 * {@link Manager}, and may be linked to a {@link Payable} record for
 * payroll purposes.</p>
 */
@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@NamedQueries({
        @NamedQuery(name = "getAllEmployees",
                query = "SELECT e FROM Employee e"),
        @NamedQuery(name = "getEmployeeByJobTitle",
                query = "SELECT e FROM Employee e WHERE e.jobTitle = :jobTitle"),
        @NamedQuery(name = "getEmployeeByDepartmentName",
                query = "SELECT e FROM Employee e WHERE e.department.departmentName = :departmentName"),
        @NamedQuery(name = "getEmployeeByManagerFirstAndLastName",
                query = "SELECT e FROM Employee e WHERE e.manager.firstName = :managerFirstName " +
                        "AND e.manager.lastName = :managerLastName")
})
public class Employee implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long id;

    /** Employee's first name (required, max 50 chars). */
    @Column(name = "first_name", nullable = false)
    @NotBlank(message = "First name must not be blank")
    @Size(max = 50)
    private String firstName;

    /** Employee's last name (required, max 50 chars). */
    @Column(name = "last_name", nullable = false)
    @NotBlank(message = "Last name must not be blank")
    @Size(max = 50)
    private String lastName;

    /** Unique email address. */
    @Email(message = "Email must be a valid address")
    @Column(unique = true)
    private String email;

    /** Contact phone number (max 20 chars). */
    @Size(max = 20)
    private String phone;

    /** Date the employee was hired (required). */
    @Column(name = "hire_date", nullable = false)
    private LocalDateTime hireDate;

    /** Job title / role of the employee (max 100 chars). */
    @Column(name = "job_title")
    @Size(max = 100)
    private String jobTitle;

    /** Monthly gross salary. */
    @Column(name = "salary")
    private BigDecimal salary;

    /** Whether the employee is currently active (defaults to {@code true}). */
    @Column(name = "is_active")
    private boolean isActive = true;

    /** The department this employee belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    /** The manager supervising this employee. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Manager manager;

    /**
     * Optional link to a payable/payroll record.
     * Uses the join column {@code payable_id} on the employee table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payable_id")
    private Payable payable;
}
