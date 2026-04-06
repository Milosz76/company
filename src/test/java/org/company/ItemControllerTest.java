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
 * Integration tests for {@link org.company.controller.ItemController}.
 */
@QuarkusTest
@TestSecurity(user = "admin", roles = {"ADMIN"})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ItemControllerTest {

    private static final String BASE = "/api/items";

    // -------------------------------------------------------------------------
    // POST /api/items/department/{deptId}
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    void createItem_validPayload_returns201() {
        String body = """
                {
                  "itemName": "Monitor",
                  "description": "27-inch 4K display",
                  "category": "Electronics",
                  "price": 1200,
                  "quantity": 5,
                  "reorderLevel": 1,
                  "supplierName": "LG"
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/1")
                .then()
                .statusCode(201)
                .body("itemName", equalTo("Monitor"))
                .body("category", equalTo("Electronics"));
    }

    @Test
    @Order(2)
    void createItem_blankName_returns400() {
        String body = """
                {
                  "itemName": "",
                  "category": "Electronics",
                  "quantity": 1
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/1")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    void createItem_nonExistentDepartment_returns404() {
        String body = """
                {
                  "itemName": "Phantom",
                  "category": "Ghost",
                  "quantity": 1
                }
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().post(BASE + "/department/99999")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // GET /api/items
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    void getAllItems_returns200WithList() {
        given()
                .when().get(BASE)
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    // -------------------------------------------------------------------------
    // GET /api/items/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(5)
    void getItemById_existingId_returns200() {
        given()
                .when().get(BASE + "/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test
    @Order(6)
    void getItemById_nonExistingId_returns404() {
        given()
                .when().get(BASE + "/99999")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // GET /api/items/category/{category}
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    void getItemsByCategory_existingCategory_returns200() {
        given()
                .when().get(BASE + "/category/Electronics")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    // -------------------------------------------------------------------------
    // PUT /api/items/{id}/department/{deptName}
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    void updateItem_nonExistingId_returns404() {
        String body = """
                {"itemName": "Ghost", "category": "X", "quantity": 1}
                """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when().put(BASE + "/99999/department/Engineering")
                .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // DELETE /api/items/{id}
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    void deleteItem_existingId_returns204() {
        String body = """
                {"itemName": "Disposable", "category": "Misc", "quantity": 1}
                """;
        int id = given()
                .contentType(ContentType.JSON).body(body)
                .post(BASE + "/department/1")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .when().delete(BASE + "/" + id)
                .then()
                .statusCode(204);
    }

    @Test
    @Order(11)
    void deleteItem_nonExistingId_returns404() {
        given()
                .when().delete(BASE + "/99999")
                .then()
                .statusCode(404);
    }
}
