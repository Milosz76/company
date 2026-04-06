package org.company;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for {@link org.company.controller.PayableController}.
 */
@QuarkusTest
@TestSecurity(user = "admin", roles = {"ADMIN"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PayableControllerTest {

    private static final String BASE = "/api/payables";



    @Test
    @Order(2)
    void createPayable_blankInvoiceNumber_returns400() {
        String body = """
                {
                  "invoiceNumber": "",
                  "dueDate": "2026-04-15T00:00:00"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/Engineering")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    void createPayable_nonExistentDepartment_returns404() {
        String body = """
                {
                  "invoiceNumber": "INV-GHOST-001",
                  "dueDate": "2026-04-15T00:00:00"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/NonExistent")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(4)
    void getAllPayables_returns200WithList() {
        given()
                .when().get(BASE)
                .then()
                .statusCode(200);
    }

    @Test
    @Order(6)
    void getPayableById_nonExistingId_returns404() {
        given()
                .when().get(BASE + "/99999")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(7)
    void getPayablesByStatus_pending_returns200() {
        given()
                .when().get(BASE + "/status/PENDING")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(8)
    void getPayablesByStatus_invalidStatus_returns400() {
        given()
                .when().get(BASE + "/status/UNKNOWN")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(9)
    void getPayablesByDepartment_existingDept_returns200() {
        given()
                .when().get(BASE + "/department/Engineering")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(11)
    void deletePayable_nonExistingId_returns404() {
        given()
                .when().delete(BASE + "/99999")
                .then()
                .statusCode(404);
    }
}
