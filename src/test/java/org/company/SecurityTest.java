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
 * Security integration tests verifying that:
 * <ul>
 *   <li>Unauthenticated requests are rejected with {@code 401}</li>
 *   <li>Wrong-role requests are rejected with {@code 403}</li>
 *   <li>Correct-role requests succeed</li>
 *   <li>{@link org.company.security.AuthController} registration and
 *       user-management endpoints enforce their access rules</li>
 * </ul>
 *
 * <p>Uses {@code @TestSecurity} to simulate different authenticated identities
 * without a real password verification round-trip.</p>
 */
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecurityTest {

    // =========================================================================
    // 401 – unauthenticated access
    // =========================================================================

    @Test
    @Order(1)
    void unauthenticated_getDepartments_returns401() {
        given()
                .when().get("/api/departments")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(2)
    void unauthenticated_createDepartment_returns401() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"departmentName\":\"Ghost\",\"location\":\"Nowhere\"}")
                .when().post("/api/departments")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(3)
    void unauthenticated_getEmployees_returns401() {
        given()
                .when().get("/api/employees")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(4)
    void unauthenticated_getItems_returns401() {
        given().when().get("/api/items").then().statusCode(401);
    }

    @Test
    @Order(5)
    void unauthenticated_getManagers_returns401() {
        given().when().get("/api/managers").then().statusCode(401);
    }

    @Test
    @Order(6)
    void unauthenticated_getPayables_returns401() {
        given().when().get("/api/payables").then().statusCode(401);
    }

    // =========================================================================
    // 403 – authenticated but wrong role
    // =========================================================================

    @Test
    @Order(10)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_createDepartment_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"departmentName\":\"Forbidden\",\"location\":\"X\"}")
                .when().post("/api/departments")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(11)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_deleteDepartment_returns403() {
        given()
                .when().delete("/api/departments/1")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(12)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_createEmployee_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"firstName\":\"X\",\"lastName\":\"Y\",\"hireDate\":\"2024-01-01T00:00:00\"}")
                .when().post("/api/employees/department/1/manager/0")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(13)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_deleteEmployee_returns403() {
        given().when().delete("/api/employees/1").then().statusCode(403);
    }

    @Test
    @Order(14)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_createItem_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"itemName\":\"X\",\"quantity\":1}")
                .when().post("/api/items/department/1")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(15)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_createManager_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"firstName\":\"X\",\"lastName\":\"Y\",\"email\":\"x@y.com\"}")
                .when().post("/api/managers/department/Engineering")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(16)
    @TestSecurity(user = "manager", roles = {"MANAGER"})
    void manager_createDepartment_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"departmentName\":\"NoAccess\",\"location\":\"X\"}")
                .when().post("/api/departments")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(17)
    @TestSecurity(user = "manager", roles = {"MANAGER"})
    void manager_deleteManager_returns403() {
        given().when().delete("/api/managers/1").then().statusCode(403);
    }

    @Test
    @Order(18)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_listUsers_returns403() {
        given().when().get("/api/auth/users").then().statusCode(403);
    }

    // =========================================================================
    // 200 / 201 – correct role succeeds
    // =========================================================================

    @Test
    @Order(20)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_getDepartments_returns200() {
        given().when().get("/api/departments").then().statusCode(200);
    }

    @Test
    @Order(21)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_getEmployees_returns200() {
        given().when().get("/api/employees").then().statusCode(200);
    }

    @Test
    @Order(22)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_getItems_returns200() {
        given().when().get("/api/items").then().statusCode(200);
    }

    @Test
    @Order(23)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_getManagers_returns200() {
        given().when().get("/api/managers").then().statusCode(200);
    }

    @Test
    @Order(24)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_getPayables_returns200() {
        given().when().get("/api/payables").then().statusCode(200);
    }

    @Test
    @Order(25)
    @TestSecurity(user = "manager", roles = {"MANAGER"})
    void manager_createEmployee_validPayload_returns201() {
        String body = """
                {
                  "firstName": "Manager",
                  "lastName": "Test",
                  "email": "mgr.test@company.org",
                  "hireDate": "2024-06-01T08:00:00",
                  "jobTitle": "Engineer"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/api/employees/department/1/manager/0")
                .then()
                .statusCode(201)
                .body("firstName", equalTo("Manager"));
    }

    @Test
    @Order(26)
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void admin_createDepartment_returns201() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"departmentName\":\"AdminCreated\",\"location\":\"Warsaw\"}")
                .when().post("/api/departments")
                .then()
                .statusCode(201)
                .body("departmentName", equalTo("AdminCreated"));
    }

    @Test
    @Order(27)
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void admin_listUsers_returns200() {
        given().when().get("/api/auth/users").then().statusCode(200)
                .body("$", not(empty()));
    }


    @Test
    @Order(31)
    void register_duplicateUsername_returns401() {
        String body = """
                {"username": "newviewer", "password": "anotherPass"}
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/api/auth/register")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(32)
    void register_blankUsername_returns401() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"\",\"password\":\"x\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(401);
    }

    // =========================================================================
    // AuthController – admin-controlled registration
    // =========================================================================

    @Test
    @Order(33)
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void admin_registerWithRole_manager_returns201() {
        String body = """
                {"username": "newmanager2", "password": "pass123", "role": "MANAGER"}
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post("/api/auth/register/admin")
                .then()
                .statusCode(201)
                .body("roles", equalTo("MANAGER"));
    }

    @Test
    @Order(34)
    @TestSecurity(user = "viewer", roles = {"VIEWER"})
    void viewer_adminRegister_returns403() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"x\",\"password\":\"y\",\"role\":\"ADMIN\"}")
                .when().post("/api/auth/register/admin")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(35)
    @TestSecurity(user = "admin", roles = {"ADMIN"})
    void admin_registerWithRole_invalidRole_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"u2\",\"password\":\"p2\",\"role\":\"SUPERUSER\"}")
                .when().post("/api/auth/register/admin")
                .then()
                .statusCode(400);
    }

    // =========================================================================
    // Public paths reachable without auth
    // =========================================================================

    @Test
    @Order(40)
    void swaggerUi_isPubliclyAccessible() {
        given().when().get("/swagger-ui").then().statusCode(anyOf(is(200), is(301), is(302)));
    }

    @Test
    @Order(41)
    void hello_isPubliclyAccessible() {
        given().when().get("/hello").then().statusCode(200);
    }
}
