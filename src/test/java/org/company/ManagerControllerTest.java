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
 * Integration tests for {@link org.company.controller.ManagerController}.
 */
@QuarkusTest
@TestSecurity(user = "admin", roles = {"ADMIN"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ManagerControllerTest {

    private static final String BASE = "/api/managers";

    @Test
    @Order(1)
    void createManager_validPayload_returns201() {
        String body = """
                {
                  "firstName": "Eva",
                  "lastName": "Green",
                  "email": "eva.green@company.org",
                  "phone": "+48999888777",
                  "hireDate": "2023-06-01T08:00:00",
                  "salary": 18000
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/Sales")
                .then()
                .statusCode(201)
                .body("firstName", equalTo("Eva"))
                .body("departmentName", equalTo("Sales"));
    }

    @Test
    @Order(2)
    void createManager_blankFirstName_returns400() {
        String body = """
                {"firstName": "", "lastName": "X", "email": "x@company.org"}
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/Sales")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    void createManager_nonExistentDepartment_returns404() {
        String body = """
                {"firstName": "Ghost", "lastName": "Mgr", "email": "ghost@company.org"}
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
    void getAllManagers_returns200WithList() {
        given()
                .when().get(BASE)
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    @Order(5)
    void getManagerById_existingId_returns200() {
        given()
                .when().get(BASE + "/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test
    @Order(6)
    void getManagerById_nonExistingId_returns404() {
        given()
                .when().get(BASE + "/99999")
                .then()
                .statusCode(404);
    }


    @Test
    @Order(8)
    void deleteManager_nonExistingId_returns404() {
        given()
                .when().delete(BASE + "/99999")
                .then()
                .statusCode(404);
    }
}
