package org.company.assembler;

import org.company.dto.request.EmployeeRequest;
import org.company.dto.response.EmployeeResponse;
import org.company.model.Employee;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Stateless utility class that converts between {@link Employee} entities,
 * {@link EmployeeRequest} DTOs and {@link EmployeeResponse} DTOs.
 *
 * <p>Department and Manager associations are resolved in the service layer;
 * this assembler only maps scalar fields.</p>
 */
public class EmployeeAssembler {

    private EmployeeAssembler() {
    }

    /**
     * Maps an {@link EmployeeRequest} onto a new (un-persisted) {@link Employee} entity.
     *
     * <p><strong>Bug fixed:</strong> the original implementation called
     * {@code model.getManager().setId(...)} on an uninitialized field,
     * guaranteeing a {@link NullPointerException}. Department / Manager
     * associations must be set by the caller (service layer) after fetching
     * the referenced entities.</p>
     *
     * @param request the incoming request DTO; must not be {@code null}
     * @return a transient {@link Employee} with scalar fields populated
     */
    public static Employee toModel(EmployeeRequest request) {
        Employee model = new Employee();
        model.setFirstName(request.getFirstName());
        model.setLastName(request.getLastName());
        model.setEmail(request.getEmail());
        model.setPhone(request.getPhone());
        model.setHireDate(request.getHireDate());
        model.setJobTitle(request.getJobTitle());
        model.setSalary(request.getSalary());
        model.setActive(request.isActive());
        return model;
    }

    /**
     * Maps a persisted {@link Employee} entity onto an {@link EmployeeResponse} DTO.
     *
     * <p><strong>Bug fixed:</strong> the original called setters on the source
     * entity instead of populating the response object.</p>
     *
     * @param employee the entity to convert; must not be {@code null}
     * @return a {@link EmployeeResponse} populated from the entity
     */
    public static EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setPhone(employee.getPhone());
        response.setHireDate(employee.getHireDate());
        response.setJobTitle(employee.getJobTitle());
        response.setSalary(employee.getSalary());
        response.setActive(employee.isActive());
        if (employee.getDepartment() != null) {
            response.setDepartmentId(employee.getDepartment().getId());
            response.setDepartmentName(employee.getDepartment().getDepartmentName());
        }
        if (employee.getManager() != null) {
            response.setManagerId(employee.getManager().getId());
            response.setManagerName(
                    employee.getManager().getFirstName() + " " + employee.getManager().getLastName());
        }
        return response;
    }

    /**
     * Converts a list of {@link Employee} entities to a list of {@link EmployeeResponse} DTOs.
     *
     * @param employees source list; must not be {@code null}
     * @return list of response DTOs (same order as input)
     */
    public static List<EmployeeResponse> toResponseList(List<Employee> employees) {
        return employees.stream()
                .map(EmployeeAssembler::toResponse)
                .collect(Collectors.toList());
    }
}
