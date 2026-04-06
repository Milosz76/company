package org.company;

import org.company.assembler.DepartmentAssembler;
import org.company.assembler.EmployeeAssembler;
import org.company.assembler.ItemAssembler;
import org.company.dto.request.DepartmentRequest;
import org.company.dto.request.EmployeeRequest;
import org.company.dto.request.ItemRequest;
import org.company.dto.response.DepartmentResponse;
import org.company.dto.response.EmployeeResponse;
import org.company.dto.response.ItemResponse;
import org.company.model.Department;
import org.company.model.Employee;
import org.company.model.Item;
import org.company.model.Manager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for assembler / mapper classes.
 *
 * <p>These are pure unit tests with no Quarkus context – they verify
 * the mapping logic without I/O or CDI.</p>
 */
class AssemblerTest {

    // -------------------------------------------------------------------------
    // DepartmentAssembler
    // -------------------------------------------------------------------------

    @Test
    void departmentAssembler_toModel_mapsAllFields() {
        DepartmentRequest req = new DepartmentRequest();
        req.setDepartmentName("Engineering");
        req.setLocation("Warsaw");
        req.setBudget(new BigDecimal("500000"));

        Department dept = DepartmentAssembler.toModel(req);

        assertEquals("Engineering", dept.getDepartmentName());
        assertEquals("Warsaw", dept.getLocation());
        assertEquals(new BigDecimal("500000"), dept.getBudget());
        assertNotNull(dept.getCreated(), "created should be auto-set when null");
    }

    @Test
    void departmentAssembler_toModel_usesProvidedCreatedDate() {
        LocalDateTime ts = LocalDateTime.of(2024, 1, 1, 0, 0);
        DepartmentRequest req = new DepartmentRequest();
        req.setDepartmentName("HR");
        req.setCreated(ts);

        Department dept = DepartmentAssembler.toModel(req);
        assertEquals(ts, dept.getCreated());
    }

    @Test
    void departmentAssembler_toResponse_mapsAllFields() {
        Department dept = new Department();
        dept.setId(1L);
        dept.setDepartmentName("Sales");
        dept.setLocation("Krakow");
        dept.setBudget(new BigDecimal("300000"));

        DepartmentResponse response = DepartmentAssembler.toResponse(dept);

        assertEquals(1L, response.getId());
        assertEquals("Sales", response.getDepartmentName());
        assertEquals("Krakow", response.getLocation());
    }

    @Test
    void departmentAssembler_toResponse_withManager_setsManagerName() {
        Manager mgr = new Manager();
        mgr.setFirstName("Alice");
        mgr.setLastName("Smith");

        Department dept = new Department();
        dept.setId(2L);
        dept.setDepartmentName("IT");
        dept.setManager(mgr);

        DepartmentResponse response = DepartmentAssembler.toResponse(dept);
        assertEquals("Alice", response.getManagerFirstName());
        assertEquals("Smith", response.getManagerLastName());
    }

    @Test
    void departmentAssembler_toResponseList_mapsAllElements() {
        Department d1 = new Department(); d1.setDepartmentName("A");
        Department d2 = new Department(); d2.setDepartmentName("B");

        List<DepartmentResponse> list = DepartmentAssembler.toResponseList(List.of(d1, d2));

        assertEquals(2, list.size());
        assertEquals("A", list.get(0).getDepartmentName());
        assertEquals("B", list.get(1).getDepartmentName());
    }

    // -------------------------------------------------------------------------
    // EmployeeAssembler
    // -------------------------------------------------------------------------

    @Test
    void employeeAssembler_toModel_mapsScalarFields() {
        EmployeeRequest req = new EmployeeRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setEmail("john.doe@company.org");
        req.setJobTitle("Developer");
        req.setSalary(new BigDecimal("10000"));

        Employee emp = EmployeeAssembler.toModel(req);

        assertEquals("John", emp.getFirstName());
        assertEquals("Doe", emp.getLastName());
        assertEquals("john.doe@company.org", emp.getEmail());
        assertEquals("Developer", emp.getJobTitle());
        // Department and Manager must NOT be set by assembler (set by service)
        assertNull(emp.getDepartment());
        assertNull(emp.getManager());
    }

    @Test
    void employeeAssembler_toResponse_mapsAllFields() {
        Department dept = new Department();
        dept.setId(1L);
        dept.setDepartmentName("Engineering");

        Manager mgr = new Manager();
        mgr.setId(1L);
        mgr.setFirstName("Alice");
        mgr.setLastName("Smith");

        Employee emp = new Employee();
        emp.setId(42L);
        emp.setFirstName("Charlie");
        emp.setLastName("Brown");
        emp.setEmail("charlie@company.org");
        emp.setJobTitle("QA");
        emp.setDepartment(dept);
        emp.setManager(mgr);

        EmployeeResponse res = EmployeeAssembler.toResponse(emp);

        assertEquals(42L, res.getId());
        assertEquals("Charlie", res.getFirstName());
        assertEquals(1L, res.getDepartmentId());
        assertEquals("Engineering", res.getDepartmentName());
        assertEquals(1L, res.getManagerId());
        assertEquals("Alice Smith", res.getManagerName());
    }

    @Test
    void employeeAssembler_toResponse_nullManagerAndDept_doesNotThrow() {
        Employee emp = new Employee();
        emp.setId(99L);
        emp.setFirstName("Orphan");
        emp.setLastName("Employee");

        assertDoesNotThrow(() -> EmployeeAssembler.toResponse(emp));
    }

    // -------------------------------------------------------------------------
    // ItemAssembler
    // -------------------------------------------------------------------------

    @Test
    void itemAssembler_toModel_mapsAllFields() {
        ItemRequest req = new ItemRequest();
        req.setItemName("Keyboard");
        req.setCategory("Peripherals");
        req.setPrice(new BigDecimal("200"));
        req.setQuantity(15);
        req.setReorderLevel(3);
        req.setSupplierName("Logitech");

        Item item = ItemAssembler.toModel(req);

        assertEquals("Keyboard", item.getItemName());
        assertEquals("Peripherals", item.getCategory());
        assertEquals(new BigDecimal("200"), item.getPrice());
        assertEquals(15, item.getQuantity());
        assertNull(item.getDepartment(), "Department must be set by service, not assembler");
        assertNotNull(item.getCreated(), "created should be auto-set when null in request");
    }

    @Test
    void itemAssembler_toResponse_withDepartment_setsDepartmentName() {
        Department dept = new Department();
        dept.setId(1L);
        dept.setDepartmentName("IT");

        Item item = new Item();
        item.setId(5L);
        item.setItemName("Switch");
        item.setDepartment(dept);

        ItemResponse res = ItemAssembler.toResponse(item);

        assertEquals(5L, res.getId());
        assertEquals("Switch", res.getItemName());
        assertEquals("IT", res.getDepartmentName());
    }

    @Test
    void itemAssembler_toResponse_nullDepartment_doesNotThrow() {
        Item item = new Item();
        item.setId(7L);
        item.setItemName("Cable");

        assertDoesNotThrow(() -> ItemAssembler.toResponse(item));
    }
}
