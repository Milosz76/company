package org.company.model;

import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * JPA entity that backs Quarkus's JAAS / JPA-based identity store.
 *
 * <p>Quarkus Security JPA reads credentials from this table at authentication
 * time.  The {@link UserDefinition} annotation marks this class as the
 * authoritative user store; the {@link Username}, {@link Password} and
 * {@link Roles} annotations point the framework at the right columns.</p>
 *
 * <h3>Password storage</h3>
 * <p>Passwords are stored as BCrypt hashes.  Plain-text passwords must
 * <em>never</em> be written to this table directly; use
 * {@link org.company.service.AuthService#register} which calls
 * {@code BcryptUtil.bcryptHash(plain)} before persisting.</p>
 *
 * <h3>Role format</h3>
 * <p>The {@code roles} column holds a comma-separated list of role names
 * (e.g. {@code "ADMIN,VIEWER"}) that map directly to the values in
 * {@link Role}.</p>
 *
 * <h3>Table name</h3>
 * <p>Named {@code app_user} to avoid clashing with the reserved SQL word
 * {@code USER} on PostgreSQL and H2.</p>
 */
@Entity
@Table(name = "app_user")
@UserDefinition
@Data
@NoArgsConstructor
@NamedQueries({
        @NamedQuery(name = "AppUser.findByUsername",
                query = "SELECT u FROM AppUser u WHERE u.username = :username"),
        @NamedQuery(name = "AppUser.findAll",
                query = "SELECT u FROM AppUser u")
})
public class AppUser implements Serializable {

    /** Primary key – auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    /**
     * Login username – must be unique across the system.
     * Mapped to the JAAS identity principal name.
     */
    @Username
    @Column(name = "username", nullable = false, unique = true)
    @NotBlank(message = "Username must not be blank")
    @Size(max = 50)
    private String username;

    /**
     * BCrypt-hashed password.
     * The {@link Password} annotation tells Quarkus Security to hash-compare
     * against this field during Basic Auth / form login.
     */
    @Password
    @Column(name = "password", nullable = false)
    @NotBlank(message = "Password must not be blank")
    private String password;

    /**
     * Comma-separated list of role names, e.g. {@code "ADMIN"} or
     * {@code "MANAGER,VIEWER"}.
     * The {@link Roles} annotation tells Quarkus Security to parse this
     * field for role-based access control.
     */
    @Roles
    @Column(name = "roles", nullable = false)
    private String roles;

    /** Whether the account is active. Inactive accounts cannot authenticate. */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    /** Timestamp when this account was created. */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * Convenience constructor used by {@link org.company.service.AuthService}.
     *
     * @param username plain username
     * @param password BCrypt-hashed password (use {@code BcryptUtil.bcryptHash})
     * @param roles    comma-separated role string
     */
    public AppUser(String username, String password, String roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }
}
