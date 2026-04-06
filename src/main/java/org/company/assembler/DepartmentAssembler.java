package org.company.assembler;

import org.company.dto.request.DepartmentRequest;
import org.company.dto.response.DepartmentResponse;
import org.company.model.Department;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Stateless utility class that converts between {@link Department} entities,
 * {@link DepartmentRequest} DTOs and {@link DepartmentResponse} DTOs.
 *
 * <p>All methods are {@code static} – no instance is required.</p>
 */
public class DepartmentAssembler {

    private DepartmentAssembler() {
    }

    /**
     * Maps a {@link DepartmentRequest} onto a new (un-persisted) {@link Department} entity.
     *
     * @param request the incoming request DTO; must not be {@code null}
     * @return a transient {@link Department} populated from the request
     */
    public static Department toModel(DepartmentRequest request) {
        Department department = new Department();
        department.setDepartmentName(request.getDepartmentName());
        department.setLocation(request.getLocation());
        department.setBudget(request.getBudget());
        department.setCreated(request.getCreated() != null ? request.getCreated() : LocalDateTime.now());
        return department;
    }

    /**
     * Maps a persisted {@link Department} entity onto a {@link DepartmentResponse} DTO.
     *
     * @param department the entity to convert; must not be {@code null}
     * @return a {@link DepartmentResponse} populated from the entity
     */
    public static DepartmentResponse toResponse(Department department) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(department.getId());
        response.setDepartmentName(department.getDepartmentName());
        response.setLocation(department.getLocation());
        response.setBudget(department.getBudget());
        response.setCreated(department.getCreated());
        if (department.getManager() != null) {
            response.setManagerFirstName(department.getManager().getFirstName());
            response.setManagerLastName(department.getManager().getLastName());
        }
        return response;
    }

    /**
     * Converts a list of {@link Department} entities to a list of {@link DepartmentResponse} DTOs.
     *
     * @param departments source list; must not be {@code null}
     * @return list of response DTOs (same order as input)
     */
    public static List<DepartmentResponse> toResponseList(List<Department> departments) {
        return departments.stream()
                .map(DepartmentAssembler::toResponse)
                .collect(Collectors.toList());
    }
}
