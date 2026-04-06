package org.company.cdi;

import jakarta.inject.Qualifier;

import java.lang.annotation.*;

/**
 * CDI qualifier that distinguishes beans produced by {@link CurrentUserProducer}
 * from other beans of the same type.
 *
 * <p>Use this on injection points where you want the current request's
 * username or roles:</p>
 *
 * <pre>{@code
 * @Inject @CurrentUser
 * Optional<String> currentUsername;
 *
 * @Inject @CurrentUser
 * Set<String> currentRoles;
 * }</pre>
 */
@Qualifier
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}
