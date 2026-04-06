package org.company.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.company.cdi.Logged;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.company.dto.request.ManagerRequest;
import org.company.dto.response.ManagerResponse;
import org.company.model.Department;
import org.company.model.Manager;

import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean managing {@link Manager} lifecycle operations.
 *
 * <p><strong>Bug fixed:</strong> original {@code createManager} and
 * {@code updateManager} were missing {@link Transactional}, causing
 * write operations to silently fail outside a transaction.</p>
 *
 * <p><strong>Bug fixed:</strong> {@code createManager} did not validate that the
 * department exists after {@code findDepartmentByName} – a {@code null} department
 * was silently persisted. Now throws {@link NotFoundException} when the department
 * is not found.</p>
 */
@Logged
@ApplicationScoped
public class ManagerService {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private DepartmentService departmentService;

    private static final Logger log = Logger.getLogger(ManagerService.class.getName());

    /**
     * Finds a {@link Manager} by its primary key.
     *
     * @param id the primary key; may be {@code null}
     * @return the matching entity, or {@code null} if not found / id is null
     */
    public Manager findManagerById(Long id) {
        if (id == null) {
            log.warning("findManagerById called with null id");
            return null;
        }
        log.info("Retrieving manager by id " + id);
        return em.find(Manager.class, id);
    }

    /**
     * Removes the {@link Manager} with the given id.
     *
     * @param id the primary key of the manager to remove
     * @throws NotFoundException if no manager exists with the given id
     */
    @Transactional
    public void removeManager(Long id) {
        Manager m = findManagerById(id);
        if (m == null) {
            throw new NotFoundException("Manager with id " + id + " not found");
        }
        log.info("Removing manager by id: " + id);
        em.remove(em.contains(m) ? m : em.merge(m));
    }

    /**
     * Persists a new {@link Manager}.
     *
     * @param request       DTO with manager data
     * @param departmentName name of the department to assign the manager to
     * @return {@link ManagerResponse} representing the saved entity
     * @throws NotFoundException if the named department does not exist
     */
    @Transactional
    public ManagerResponse createManager(ManagerRequest request, String departmentName) {
        Department dept = departmentService.findDepartmentByName(departmentName);
        if (dept == null) {
            throw new NotFoundException("Department '" + departmentName + "' not found");
        }
        Manager m = new Manager();
        m.setFirstName(request.getFirstName());
        m.setLastName(request.getLastName());
        m.setEmail(request.getEmail());
        m.setPhone(request.getPhone());
        m.setHireDate(request.getHireDate());
        m.setSalary(request.getSalary());
        m.setDepartment(dept);
        em.persist(m);
        em.flush();
        log.info("Created manager " + m.getFirstName() + " " + m.getLastName() + " id=" + m.getId());
        return toResponse(m);
    }

    /**
     * Updates an existing {@link Manager}.
     *
     * @param request        DTO with updated values
     * @param id             primary key of the manager to update
     * @param departmentName name of the (possibly new) department
     * @return {@link ManagerResponse} representing the merged entity
     * @throws NotFoundException if no manager exists with the given id
     */
    @Transactional
    public ManagerResponse updateManager(ManagerRequest request, Long id, String departmentName) {
        Manager m = findManagerById(id);
        if (m == null) {
            throw new NotFoundException("Manager with id " + id + " not found");
        }
        m.setFirstName(request.getFirstName());
        m.setLastName(request.getLastName());
        m.setEmail(request.getEmail());
        m.setPhone(request.getPhone());
        m.setSalary(request.getSalary());
        m.setDepartment(departmentService.findDepartmentByName(departmentName));
        Manager merged = em.merge(m);
        log.info("Updated manager id=" + id);
        return toResponse(merged);
    }

    /**
     * Returns all managers.
     *
     * @return list of {@link ManagerResponse} DTOs
     */
    public List<ManagerResponse> getAllManagers() {
        return em.createNamedQuery("getAllManagers", Manager.class)
                .getResultList()
                .stream()
                .map(this::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private ManagerResponse toResponse(Manager m) {
        ManagerResponse r = new ManagerResponse();
        r.setId(m.getId());
        r.setFirstName(m.getFirstName());
        r.setLastName(m.getLastName());
        r.setEmail(m.getEmail());
        r.setPhone(m.getPhone());
        r.setHireDate(m.getHireDate());
        r.setSalary(m.getSalary());
        if (m.getDepartment() != null) {
            r.setDepartmentId(m.getDepartment().getId());
            r.setDepartmentName(m.getDepartment().getDepartmentName());
        }
        return r;
    }
}
