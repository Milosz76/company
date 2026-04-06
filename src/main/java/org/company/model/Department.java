package org.company.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * JPA entity representing a company department.
 *
 * <p>A {@code Department} has a one-to-one relationship with a {@link Manager},
 * one-to-many with {@link Employee}, {@link Item}, and {@link Payable}.</p>
 */
@Entity
@Table(name = "department")
@Data
@NoArgsConstructor
@NamedQuery(name = "getAllDepartments", query = "SELECT d FROM Department d")
@NamedQuery(name = "getDepartmentByName", query = "SELECT d FROM Department d WHERE d.departmentName = :departmentName")
public class Department implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Long id;

    /** Unique human-readable name of the department (max 100 chars). */
    @Column(name = "department_name", nullable = false, unique = true)
    @NotBlank(message = "Department name must not be blank")
    @Size(max = 100)
    private String departmentName;

    /** Physical or logical location of the department (max 100 chars). */
    @Size(max = 100)
    @Column(name = "location")
    private String location;

    /** Annual budget allocated to this department. */
    @Column(name = "budget")
    private BigDecimal budget;

    /** Timestamp when the department was created. */
    @Column(name = "created_at")
    private LocalDateTime created;

    /** The manager responsible for this department. */
    @OneToOne(mappedBy = "department", fetch = FetchType.LAZY)
    private Manager manager;

    /** Employees assigned to this department. */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private Set<Employee> employees = new HashSet<>();

    /** Inventory items belonging to this department. */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private Set<Item> items = new HashSet<>();

    /** Payable invoices associated with this department. */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private Set<Payable> payables = new HashSet<>();
}
