package org.company.cdi;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

import java.security.Principal;
import java.util.Set;

/**
 * CDI producer bean that exposes useful security context objects as
 * injectable CDI beans, so application code never has to depend on
 * {@link SecurityIdentity} directly.
 *
 * <h3>Produced types</h3>
 * <ul>
 *   <li>{@link Principal} – the authenticated principal (or a guest principal
 *       if the request is unauthenticated)</li>
 *   <li>{@code String} qualified with {@link CurrentUser} –
 *       the username string, or {@code null} for anonymous requests</li>
 *   <li>{@code Set<String>} qualified with {@link CurrentUser} – the roles
 *       held by the current principal</li>
 * </ul>
 *
 * <h3>Usage example</h3>
 * <pre>{@code
 * @Inject @CurrentUser
 * String username;
 *
 * @Inject @CurrentUser
 * Set<String> roles;
 * }</pre>
 */
@RequestScoped
public class CurrentUserProducer {

    @Inject
    SecurityIdentity identity;

    /**
     * Produces the authenticated {@link Principal}.
     * Returns a synthetic "guest" principal when the request is anonymous.
     *
     * @return the current principal; never {@code null}
     */
    @Produces
    @RequestScoped
    public Principal producePrincipal() {
        if (identity == null || identity.isAnonymous()) {
            return () -> "anonymous";
        }
        return identity.getPrincipal();
    }

    /**
     * Produces the username of the authenticated user.
     *
     * <p>Uses {@code @Dependent} scope (no explicit scope annotation) so that
     * CDI does not attempt to create a proxy for {@code String}, which is a
     * {@code final} class and cannot be subclassed.</p>
     *
     * @return the username string, or {@code null} for anonymous requests
     */
    @Produces
    @CurrentUser
    public String produceUsername() {
        if (identity == null || identity.isAnonymous()) {
            return null;
        }
        return identity.getPrincipal().getName();
    }

    /**
     * Produces the set of roles held by the current principal.
     *
     * @return an immutable set of role strings (may be empty)
     */
    @Produces
    @RequestScoped
    @CurrentUser
    public Set<String> produceRoles() {
        if (identity == null || identity.isAnonymous()) {
            return Set.of();
        }
        return identity.getRoles();
    }
}
