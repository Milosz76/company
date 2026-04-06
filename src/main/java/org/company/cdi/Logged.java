package org.company.cdi;

import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.*;

/**
 * CDI interceptor binding that activates {@link AuditInterceptor}.
 *
 * <p>Annotate any CDI bean method (or an entire bean class) with
 * {@code @Logged} to have every invocation logged automatically with
 * the caller's identity, the method name, execution time and outcome.</p>
 *
 * <pre>{@code
 * @ApplicationScoped
 * @Logged
 * public class DepartmentService { ... }
 * }</pre>
 */
@Inherited
@InterceptorBinding
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Logged {
}
