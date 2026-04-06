package org.company.cdi;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import java.util.logging.Logger;

/**
 * CDI {@link Interceptor} that provides automatic audit logging for any
 * bean method annotated with {@link Logged} (or whose class is annotated).
 *
 * <h3>What it logs</h3>
 * <ul>
 *   <li>The authenticated username (or {@code anonymous} if unauthenticated)</li>
 *   <li>The fully-qualified method being invoked</li>
 *   <li>Elapsed time in milliseconds</li>
 *   <li>Whether the invocation succeeded or threw an exception</li>
 * </ul>
 *
 * <h3>Example output</h3>
 * <pre>
 * AUDIT | user=admin | method=DepartmentService#createNewDepartment | duration=12ms | status=OK
 * AUDIT | user=alice  | method=EmployeeService#removeEmployee        | duration=3ms  | status=EXCEPTION: Employee with id 99 not found
 * </pre>
 *
 * <h3>Priority</h3>
 * <p>Runs at {@code Interceptor.Priority.APPLICATION + 1} so it wraps application
 * logic after framework interceptors (validation, transaction) have fired.</p>
 */
@Logged
@Interceptor
@Priority(Interceptor.Priority.APPLICATION + 1)
public class AuditInterceptor {

    private static final Logger log = Logger.getLogger(AuditInterceptor.class.getName());

    @Inject
    SecurityIdentity identity;

    /**
     * Wraps the target method invocation with entry/exit audit log records.
     *
     * @param ctx the CDI invocation context
     * @return whatever the target method returns
     * @throws Exception if the target method throws; the exception is re-thrown
     *                   after logging
     */
    @AroundInvoke
    public Object auditLog(InvocationContext ctx) throws Exception {
        String user = (identity != null && !identity.isAnonymous())
                ? identity.getPrincipal().getName()
                : "anonymous";

        String method = ctx.getTarget().getClass().getSimpleName()
                + "#" + ctx.getMethod().getName();

        long start = System.currentTimeMillis();
        try {
            Object result = ctx.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info(String.format("AUDIT | user=%-20s | method=%-50s | duration=%dms | status=OK",
                    user, method, elapsed));
            return result;
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.warning(String.format("AUDIT | user=%-20s | method=%-50s | duration=%dms | status=EXCEPTION: %s",
                    user, method, elapsed, e.getMessage()));
            throw e;
        }
    }
}
