package org.company.model;

/**
 * Application roles used by JAAS / Quarkus Security for access-control decisions.
 *
 * <ul>
 *   <li>{@code ADMIN}   – full read/write access to every resource</li>
 *   <li>{@code MANAGER} – read/write access to employees and items; read-only for
 *                         departments and payables</li>
 *   <li>{@code VIEWER}  – read-only access to all resources</li>
 * </ul>
 *
 * <p>The string values returned by {@link #getValue()} are the exact strings
 * stored in the {@code app_user.roles} column and matched against
 * {@code @RolesAllowed} annotations.</p>
 */
public enum Role {

    /** Full administrative access. */
    ADMIN("ADMIN"),

    /** Departmental management access. */
    MANAGER("MANAGER"),

    /** Read-only access. */
    VIEWER("VIEWER");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    /**
     * Returns the string representation stored in the database and used
     * in {@code @RolesAllowed} annotations.
     *
     * @return the role string, e.g. {@code "ADMIN"}
     */
    public String getValue() {
        return value;
    }
}
