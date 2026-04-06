package org.company.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.company.cdi.Logged;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.company.assembler.DepartmentAssembler;
import org.company.dto.request.DepartmentRequest;
import org.company.dto.response.DepartmentResponse;
import org.company.model.Department;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean that manages {@link Department} lifecycle operations.
 *
 * <p>All write operations are wrapped in a JTA transaction via
 * {@link Transactional}. Read operations execute within the default
 * persistence context without starting a new transaction.</p>
 */
@Logged
@ApplicationScoped
public class DepartmentService {

    @PersistenceContext
    private EntityManager em;

    private static final Logger log = Logger.getLogger(DepartmentService.class.getName());

    /**
     * Persists a new {@link Department} derived from the supplied request.
     *
     * @param request DTO containing department data; must not be {@code null}
     * @return a {@link DepartmentResponse} representing the saved entity
     */
    @Transactional
    public DepartmentResponse createNewDepartment(DepartmentRequest request) {
        Department dept = DepartmentAssembler.toModel(request);
        if (dept.getCreated() == null) {
            dept.setCreated(LocalDateTime.now());
        }
        em.persist(dept);
        em.flush(); // ensure id is populated before mapping to response
        log.info("Department created with id " + dept.getId());
        return DepartmentAssembler.toResponse(dept);
    }

    /**
     * Updates an existing {@link Department} identified by {@code departmentId}.
     *
     * <p><strong>Bug fixed:</strong> original tried {@code em.find(DepartmentRequest.class, id)}
     * which attempts to load a non-entity DTO from the database.</p>
     *
     * @param departmentId  the id of the department to update
     * @param request       DTO containing updated values; must not be {@code null}
     * @return a {@link DepartmentResponse} reflecting the merged state
     * @throws NotFoundException if no department exists with the given id
     */
    @Transactional
    public DepartmentResponse updateDepartment(Long departmentId, DepartmentRequest request) {
        Department existing = findDepartmentById(departmentId);
        if (existing == null) {
            throw new NotFoundException("Department with id " + departmentId + " not found");
        }
        existing.setDepartmentName(request.getDepartmentName());
        existing.setLocation(request.getLocation());
        existing.setBudget(request.getBudget());
        if (request.getCreated() != null) {
            existing.setCreated(request.getCreated());
        }
        Department merged = em.merge(existing);
        log.info("Department updated: " + departmentId);
        return DepartmentAssembler.toResponse(merged);
    }

    /**
     * Removes the {@link Department} with the given id.
     *
     * <p><strong>Bug fixed:</strong> original called {@code findDepartmentById(id)}
     * <em>after</em> removal, returning {@code null} (or throwing) instead of
     * completing cleanly.</p>
     *
     * @param id the id of the department to remove
     * @throws NotFoundException if no department exists with the given id
     */
    @Transactional
    public void removeDepartment(Long id) {
        Department dept = findDepartmentById(id);
        if (dept == null) {
            throw new NotFoundException("Department with id " + id + " not found");
        }
        em.remove(em.contains(dept) ? dept : em.merge(dept));
        log.info("Removed department id " + id);
    }

    /**
     * Finds a {@link Department} by its primary key.
     *
     * @param id the primary key; may be {@code null}
     * @return the matching entity, or {@code null} if not found / id is null
     */
    public Department findDepartmentById(Long id) {
        if (id == null) {
            log.warning("findDepartmentById called with null id");
            return null;
        }
        log.info("Retrieving department with id " + id);
        return em.find(Department.class, id);
    }

    /**
     * Finds a {@link Department} by its unique name.
     *
     * <p><strong>Bug fixed:</strong> original used {@code em.find(Department.class, name)}
     * which only works with primary keys, not string fields.</p>
     *
     * @param name the department name; must not be blank
     * @return the matching entity, or {@code null} if not found
     */
    public Department findDepartmentByName(String name) {
        if (name == null || name.isBlank()) {
            log.warning("findDepartmentByName called with blank name");
            return null;
        }
        log.info("Retrieving department by name: " + name);
        try {
            TypedQuery<Department> query = em.createNamedQuery("getDepartmentByName", Department.class);
            query.setParameter("departmentName", name);
            return query.getSingleResult();
        } catch (NoResultException e) {
            log.warning("Department not found for name: " + name);
            return null;
        }
    }

    /**
     * Returns all departments.
     *
     * @return list of {@link DepartmentResponse} DTOs (may be empty, never {@code null})
     */
    public List<DepartmentResponse> getAllDepartments() {
        log.info("Retrieving all departments");
        TypedQuery<Department> query = em.createNamedQuery("getAllDepartments", Department.class);
        return DepartmentAssembler.toResponseList(query.getResultList());
    }
}
