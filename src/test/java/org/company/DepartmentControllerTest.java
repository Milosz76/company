package org.company;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for {@link org.company.controller.DepartmentController}.
 *
 * <p>Tests run against an in-memory H2 database configured in
 * {@code application.properties} under the {@code %test} profile.</p>
 */
@QuarkusTest
@TestSecurity(user = "admin", roles = {"ADMIN"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DepartmentControllerTest {

    private static final String BASE = "/api/departments";

    // -------------------------------------------------------------------------
    // POST /api/departments
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    void createDepartment_validPayload_returns201() {
        String body = """
                {
                  "departmentName": "TestDept",
                  "location": "Warsaw",
                  "budget": 100000
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE)
                .then()
                .statusCode(201)
                .body("departmentName", equalTo("TestDept"))
                .body("location", equalTo("Warsaw"));
    }

    @Test
    @Order(2)
    void createDepartment_blankName_returns400() {
        String body = """
                {
                  "departmentName": "",
                  "location": "Warsaw"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE)
                .then()
                .statusCode(400);
    }

    // -------------------------------------------------------------------------
    // GET /api/departments
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    void getAllDepartments_returns200WithList() {
        given()
                .when().get(BASE)
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    // -------------------------------------------------------------------------
    // GET /api/departments/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void getDepartmentById_existingId_returns200() {
        given()
                .when().get(BASE + "/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test
    @Order(5)
    void getDepartmentById_nonExistingId_returns404() {
        given()
                .when().get(BASE + "/99999")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // PUT /api/departments/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(6)
    void updateDepartment_validPayload_returns200() {
        String body = """
                {
                  "departmentName": "UpdatedDept",
                  "location": "Krakow",
                  "budget": 200000
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().put(BASE + "/1")
                .then()
                .statusCode(200)
                .body("departmentName", equalTo("UpdatedDept"));
    }

    @Test
    @Order(7)
    void updateDepartment_nonExistingId_returns404() {
        String body = """
                {
                  "departmentName": "Ghost",
                  "location": "Nowhere"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().put(BASE + "/99999")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // DELETE /api/departments/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(8)
    void deleteDepartment_existingId_returns204() {
        // First create one to delete
        String body = """
                {"departmentName": "ToDelete", "location": "Nowhere", "budget": 0}
                """;
        int id = given()
                .contentType(ContentType.JSON).body(body)
                .post(BASE).then().statusCode(201)
                .extract().path("id");

        given()
                .when().delete(BASE + "/" + id)
                .then()
                .statusCode(204);
    }

    @Test
    @Order(9)
    void deleteDepartment_nonExistingId_returns404() {
        given()
                .when().delete(BASE + "/99999")
                .then()
                .statusCode(404);
    }
}
