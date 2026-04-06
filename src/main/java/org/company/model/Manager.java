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
import java.util.HashSet;
import java.util.Set;

/**
 * JPA entity representing a department manager.
 *
 * <p>Each {@code Manager} is linked to exactly one {@link Department} and
 * supervises zero or more {@link Employee} instances.</p>
 */
@Entity
@Table(name = "manager")
@Data
@NoArgsConstructor
@NamedQuery(name = "getAllManagers", query = "SELECT m FROM Manager m")
public class Manager implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "manager_id")
    private Long id;

    /** Manager's first name (required, max 50 chars). */
    @Column(name = "first_name", nullable = false)
    @NotBlank(message = "First name must not be blank")
    @Size(max = 50)
    private String firstName;

    /** Manager's last name (required, max 50 chars). */
    @Column(name = "last_name", nullable = false)
    @NotBlank(message = "Last name must not be blank")
    @Size(max = 50)
    private String lastName;

    /** Unique email address (max 100 chars). */
    @Email(message = "Email must be a valid address")
    @Column(unique = true)
    @Size(max = 100)
    private String email;

    /** Contact phone number (max 20 chars). */
    @Size(max = 20)
    private String phone;

    /** Date the manager was hired. */
    @Column(name = "hire_date")
    private LocalDateTime hireDate;

    /** Monthly salary of the manager. */
    @Column(name = "salary")
    private BigDecimal salary;

    /**
     * The department this manager is responsible for.
     * Owning side of the {@link Department#manager} one-to-one relationship.
     */
    @OneToOne
    @JoinColumn(name = "department_id")
    private Department department;

    /** Employees supervised by this manager. */
    @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY)
    private Set<Employee> employees = new HashSet<>();
}
