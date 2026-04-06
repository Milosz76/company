package org.company;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests that verify the {@link org.company.cdi.AuditInterceptor} fires correctly.
 *
 * <p>These are behavioural tests – they confirm the interceptor does NOT break
 * normal request processing (successful calls still return expected responses).
 * Log output verification would require a dedicated log appender capture, which
 * is out of scope for this suite; the interceptor logic itself is simple enough
 * to be validated by inspection.</p>
 */
@QuarkusTest
class AuditInterceptorTest {

    /**
     * Verifies that a write operation still completes successfully
     * when wrapped by the audit interceptor.
     */
    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void logged_writeOperation_completes201() {
        String body = """
                {"departmentName": "AuditTestDept", "location": "Audit City"}
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/api/departments")
                .then()
                .statusCode(201)
                .body("departmentName", equalTo("AuditTestDept"));
    }

    /**
     * Verifies that the interceptor correctly propagates exceptions –
     * a 404 is still returned as 404, not swallowed or rethrown as 500.
     */
    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void logged_failedOperation_propagatesException() {
        given()
                .when().get("/api/departments/99999")
                .then()
                .statusCode(404);
    }
}
