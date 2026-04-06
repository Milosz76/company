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
 * Integration tests for {@link org.company.controller.EmployeeController}.
 */
@QuarkusTest
@TestSecurity(user = "admin", roles = {"ADMIN"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EmployeeControllerTest {

    private static final String BASE = "/api/employees";

    // -------------------------------------------------------------------------
    // POST /api/employees/department/{deptId}/manager/{mgrId}
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    void createEmployee_validPayload_returns201() {
        String body = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "john.doe.test@company.org",
                  "phone": "+48111222333",
                  "hireDate": "2024-01-15T09:00:00",
                  "jobTitle": "QA Engineer",
                  "salary": 9000,
                  "isActive": true
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/1/manager/1")
                .then()
                .statusCode(201)
                .body("firstName", equalTo("John"))
                .body("lastName", equalTo("Doe"))
                .body("jobTitle", equalTo("QA Engineer"));
    }

    @Test
    @Order(2)
    void createEmployee_blankFirstName_returns400() {
        String body = """
                {
                  "firstName": "",
                  "lastName": "Doe",
                  "email": "blank@company.org",
                  "hireDate": "2024-01-15T09:00:00"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/1/manager/1")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    void createEmployee_nonExistentDepartment_returns404() {
        String body = """
                {
                  "firstName": "Jane",
                  "lastName": "Smith",
                  "email": "jane.smith.x@company.org",
                  "hireDate": "2024-01-15T09:00:00"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/99999/manager/0")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // GET /api/employees
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void getAllEmployees_returns200WithList() {
        given()
                .when().get(BASE)
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    // -------------------------------------------------------------------------
    // GET /api/employees/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void getEmployeeById_existingId_returns200() {
        given()
                .when().get(BASE + "/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test
    @Order(6)
    void getEmployeeById_nonExistingId_returns404() {
        given()
                .when().get(BASE + "/99999")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // GET /api/employees/jobtitle/{jobTitle}
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    void getEmployeeByJobTitle_existingTitle_returns200() {
        given()
                .when().get(BASE + "/jobtitle/Software Engineer")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    @Order(8)
    void getEmployeeByJobTitle_unknownTitle_returnsEmptyList() {
        given()
                .when().get(BASE + "/jobtitle/NonExistentTitle")
                .then()
                .statusCode(200)
                .body("$", empty());
    }

    // -------------------------------------------------------------------------
    // GET /api/employees/department/{name}
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    void getEmployeeByDepartment_existingDept_returns200() {
        given()
                .when().get(BASE + "/department/Engineering")
                .then()
                .statusCode(200);
    }

    // -------------------------------------------------------------------------
    // GET /api/employees/manager/{firstName}/{lastName}
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void getEmployeeByManagerName_existingManager_returns200() {
        given()
                .when().get(BASE + "/manager/Alice/Smith")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/employees/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(11)
    void deleteEmployee_existingId_returns204() {
        // Create first
        String body = """
                {
                  "firstName": "Temp",
                  "lastName": "User",
                  "email": "temp.user.del@company.org",
                  "hireDate": "2024-01-01T00:00:00"
                }
                """;
        int id = given()
                .contentType(ContentType.JSON).body(body)
                .post(BASE + "/department/1/manager/0")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .when().delete(BASE + "/" + id)
                .then()
                .statusCode(204);
    }

    @Test
    @Order(12)
    void deleteEmployee_nonExistingId_returns404() {
        given()
                .when().delete(BASE + "/99999")
                .then()
                .statusCode(404);
    }
}
