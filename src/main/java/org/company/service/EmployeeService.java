package org.company.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.company.cdi.Logged;
import jakarta.inject.Inject;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.company.assembler.EmployeeAssembler;
import org.company.dto.request.EmployeeRequest;
import org.company.dto.response.EmployeeResponse;
import org.company.model.Department;
import org.company.model.Employee;
import org.company.model.Manager;

import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean managing {@link Employee} lifecycle operations.
 *
 * <p><strong>Bugs fixed:</strong></p>
 * <ul>
 *   <li>{@code createEmployee} and {@code updateEmployeeDetails} were persisting/finding
 *       DTO classes ({@code EmployeeResponse}, {@code EmployeeRequest}) instead of the
 *       {@link Employee} entity.</li>
 *   <li>{@code removeEmployee} called {@code findEmployeeById} after removal, returning
 *       {@code null} instead of completing cleanly.</li>
 *   <li>Query methods returned {@code null} on blank input; they now return empty lists.</li>
 * </ul>
 */
@Logged
@ApplicationScoped
public class EmployeeService {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private DepartmentService departmentService;

    @Inject
    private ManagerService managerService;

    private static final Logger log = Logger.getLogger(EmployeeService.class.getName());

    /**
     * Persists a new {@link Employee}.
     *
     * @param request      scalar employee fields; must not be {@code null}
     * @param departmentId id of the department to assign
     * @param managerId    id of the supervising manager (may be {@code null})
     * @return {@link EmployeeResponse} representing the saved entity
     */
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request, Long departmentId, Long managerId) {
        Employee emp = EmployeeAssembler.toModel(request);

        Department dept = departmentService.findDepartmentById(departmentId);
        if (dept == null) {
            throw new NotFoundException("Department with id " + departmentId + " not found");
        }
        emp.setDepartment(dept);

        if (managerId != null) {
            Manager mgr = managerService.findManagerById(managerId);
            if (mgr == null) {
                throw new NotFoundException("Manager with id " + managerId + " not found");
            }
            emp.setManager(mgr);
        }

        em.persist(emp);
        em.flush();
        log.info("Employee created: " + emp.getFirstName() + " " + emp.getLastName() + " id=" + emp.getId());
        return EmployeeAssembler.toResponse(emp);
    }

    /**
     * Updates the scalar fields and associations of an existing {@link Employee}.
     *
     * <p><strong>Bug fixed:</strong> original attempted {@code em.find(EmployeeRequest.class, id)}
     * which looks up a non-entity DTO class.</p>
     *
     * @param request      updated field values
     * @param employeeId   id of the employee to update
     * @param departmentId id of the (possibly new) department
     * @param managerId    id of the (possibly new) manager (may be {@code null})
     * @return {@link EmployeeResponse} reflecting the merged state
     * @throws NotFoundException if any referenced entity is not found
     */
    @Transactional
    public EmployeeResponse updateEmployeeDetails(EmployeeRequest request, Long employeeId,
                                                  Long departmentId, Long managerId) {
        Employee emp = findEmployeeById(employeeId);
        if (emp == null) {
            throw new NotFoundException("Employee with id " + employeeId + " not found");
        }
        emp.setFirstName(request.getFirstName());
        emp.setLastName(request.getLastName());
        emp.setEmail(request.getEmail());
        emp.setPhone(request.getPhone());
        emp.setHireDate(request.getHireDate());
        emp.setJobTitle(request.getJobTitle());
        emp.setSalary(request.getSalary());
        emp.setActive(request.isActive());

        Department dept = departmentService.findDepartmentById(departmentId);
        if (dept == null) {
            throw new NotFoundException("Department with id " + departmentId + " not found");
        }
        emp.setDepartment(dept);

        if (managerId != null) {
            Manager mgr = managerService.findManagerById(managerId);
            if (mgr == null) {
                throw new NotFoundException("Manager with id " + managerId + " not found");
            }
            emp.setManager(mgr);
        }

        Employee merged = em.merge(emp);
        log.info("Employee updated: " + merged.getFirstName() + " " + merged.getLastName());
        return EmployeeAssembler.toResponse(merged);
    }

    /**
     * Returns all employees.
     *
     * @return list of {@link EmployeeResponse} DTOs (may be empty)
     */
    public List<EmployeeResponse> getAllEmployees() {
        TypedQuery<Employee> query = em.createNamedQuery("getAllEmployees", Employee.class);
        log.info("Retrieving all employees");
        return EmployeeAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns employees with the given job title.
     *
     * @param jobTitle the job title to filter by; blank input returns empty list
     * @return list of {@link EmployeeResponse} DTOs
     */
    public List<EmployeeResponse> getEmployeeByJobTitle(String jobTitle) {
        if (jobTitle == null || jobTitle.isBlank()) {
            log.warning("getEmployeeByJobTitle called with blank value");
            return Collections.emptyList();
        }
        TypedQuery<Employee> query = em.createNamedQuery("getEmployeeByJobTitle", Employee.class);
        query.setParameter("jobTitle", jobTitle);
        log.info("Query employees by jobTitle: " + jobTitle);
        return EmployeeAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns employees belonging to the named department.
     *
     * @param departmentName department name filter; blank input returns empty list
     * @return list of {@link EmployeeResponse} DTOs
     */
    public List<EmployeeResponse> getEmployeeByDepartmentName(String departmentName) {
        if (departmentName == null || departmentName.isBlank()) {
            log.warning("getEmployeeByDepartmentName called with blank value");
            return Collections.emptyList();
        }
        TypedQuery<Employee> query = em.createNamedQuery("getEmployeeByDepartmentName", Employee.class);
        query.setParameter("departmentName", departmentName);
        log.info("Query employees by departmentName: " + departmentName);
        return EmployeeAssembler.toResponseList(query.getResultList());
    }

    /**
     * Returns employees supervised by the manager with the given name.
     *
     * @param managerFirstName manager's first name
     * @param managerLastName  manager's last name
     * @return list of {@link EmployeeResponse} DTOs
     */
    public List<EmployeeResponse> getEmployeeByManagerFirstAndLastName(String managerFirstName,
                                                                        String managerLastName) {
        if (managerFirstName == null || managerFirstName.isBlank()
                || managerLastName == null || managerLastName.isBlank()) {
            log.warning("getEmployeeByManagerFirstAndLastName called with blank value(s)");
            return Collections.emptyList();
        }
        TypedQuery<Employee> query = em.createNamedQuery("getEmployeeByManagerFirstAndLastName", Employee.class);
        query.setParameter("managerFirstName", managerFirstName);
        query.setParameter("managerLastName", managerLastName);
        log.info("Query employees by manager: " + managerFirstName + " " + managerLastName);
        return EmployeeAssembler.toResponseList(query.getResultList());
    }

    /**
     * Finds an employee by primary key.
     *
     * @param id primary key; may be {@code null}
     * @return the {@link Employee} entity, or {@code null} if not found
     */
    public Employee findEmployeeById(Long id) {
        if (id == null) {
            log.warning("findEmployeeById called with null id");
            return null;
        }
        log.info("Finding employee by id: " + id);
        return em.find(Employee.class, id);
    }

    /**
     * Removes the employee with the given id.
     *
     * <p><strong>Bug fixed:</strong> original called {@code findEmployeeById(id)}
     * <em>after</em> the removal (returning {@code null}) and returned the entity.</p>
     *
     * @param id primary key of the employee to remove
     * @throws NotFoundException if no employee exists with the given id
     */
    @Transactional
    public void removeEmployee(Long id) {
        Employee emp = findEmployeeById(id);
        if (emp == null) {
            throw new NotFoundException("Employee with id " + id + " not found");
        }
        em.remove(em.contains(emp) ? emp : em.merge(emp));
        log.info("Employee removed id: " + id);
    }
}
