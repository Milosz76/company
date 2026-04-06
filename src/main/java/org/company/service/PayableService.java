package org.company.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.company.cdi.Logged;
import jakarta.inject.Inject;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.company.model.Payable;
import org.company.model.Status;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean managing {@link Payable} lifecycle operations.
 *
 * <p><strong>Bug fixed:</strong> original {@code PayableService} was placed in
 * {@code org.company.model} (an entity package). It has been moved to the
 * correct {@code org.company.service} package.</p>
 *
 * <p>Additional fix: {@code getPayableByDepartmentId} used the wrong named
 * query parameter {@code :departmentId} – the named query defines {@code :id}.</p>
 */
@Logged
@ApplicationScoped
public class PayableService {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private DepartmentService departmentService;

    private static final Logger log = Logger.getLogger(PayableService.class.getName());

    /**
     * Persists a new {@link Payable} record linked to the named department.
     *
     * @param payable        the payable data (without id)
     * @param departmentName the name of the owning department
     * @return the persisted {@link Payable}
     * @throws NotFoundException if the department is not found
     */
    @Transactional
    public Payable createPayable(Payable payable, String departmentName) {
        Payable p = new Payable();
        p.setInvoiceNumber(payable.getInvoiceNumber());
        p.setVendorName(payable.getVendorName());
        p.setAmount(payable.getAmount());
        p.setDueDate(payable.getDueDate());
        p.setStatus(payable.getStatus() != null ? payable.getStatus() : Status.PENDING);
        p.setDescription(payable.getDescription());
        p.setCreated(LocalDateTime.now());
        p.setDepartment(departmentService.findDepartmentByName(departmentName));
        if (p.getDepartment() == null) {
            throw new NotFoundException("Department '" + departmentName + "' not found");
        }
        em.persist(p);
        em.flush();
        log.info("Created payable id=" + p.getId() + " invoice=" + p.getInvoiceNumber());
        return p;
    }

    /**
     * Updates an existing {@link Payable}.
     *
     * @param payable        updated field values
     * @param id             primary key of the payable to update
     * @param departmentName name of the (possibly new) owning department
     * @return the merged {@link Payable}
     * @throws NotFoundException if the payable or department is not found
     */
    @Transactional
    public Payable updatePayable(Payable payable, Long id, String departmentName) {
        Payable p = findPayableById(id);
        if (p == null) {
            throw new NotFoundException("Payable with id " + id + " not found");
        }
        p.setInvoiceNumber(payable.getInvoiceNumber());
        p.setVendorName(payable.getVendorName());
        p.setAmount(payable.getAmount());
        p.setDueDate(payable.getDueDate());
        p.setPaymentDate(payable.getPaymentDate());
        p.setStatus(payable.getStatus());
        p.setDescription(payable.getDescription());
        p.setDepartment(departmentService.findDepartmentByName(departmentName));
        log.info("Updated payable id=" + id);
        return em.merge(p);
    }

    /**
     * Removes the {@link Payable} with the given id.
     *
     * @param id primary key of the payable to remove
     * @throws NotFoundException if no payable exists with the given id
     */
    @Transactional
    public void removePayable(Long id) {
        Payable p = findPayableById(id);
        if (p == null) {
            throw new NotFoundException("Payable with id " + id + " not found");
        }
        em.remove(em.contains(p) ? p : em.merge(p));
        log.info("Removed payable id=" + id);
    }

    /**
     * Finds a payable by primary key.
     *
     * @param id primary key; may be {@code null}
     * @return the {@link Payable} entity, or {@code null} if not found
     */
    public Payable findPayableById(Long id) {
        if (id == null) {
            log.warning("findPayableById called with null id");
            return null;
        }
        return em.find(Payable.class, id);
    }

    /**
     * Returns all payables.
     *
     * @return list of {@link Payable} entities (may be empty)
     */
    public List<Payable> getAllPayable() {
        return em.createNamedQuery("getAllPayable", Payable.class).getResultList();
    }

    /**
     * Returns payables with the given status.
     *
     * @param status the {@link Status} to filter by
     * @return list of matching payables
     */
    public List<Payable> getAllPayableByStatus(Status status) {
        if (status == null) {
            return Collections.emptyList();
        }
        TypedQuery<Payable> query = em.createNamedQuery("getAllPayableByStatus", Payable.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

    /**
     * Finds payables by invoice number.
     *
     * @param invoiceNumber the invoice number to look up
     * @return list of matching payables
     */
    public List<Payable> getInvoiceByNumber(String invoiceNumber) {
        TypedQuery<Payable> query = em.createNamedQuery("getInvoiceByNumber", Payable.class);
        query.setParameter("invoiceNumber", invoiceNumber);
        return query.getResultList();
    }

    /**
     * Returns payables for the named department.
     *
     * @param departmentName department name filter
     * @return list of matching payables
     */
    public List<Payable> getPayableByDepartmentName(String departmentName) {
        TypedQuery<Payable> query = em.createNamedQuery("getPayableByDepartmentName", Payable.class);
        query.setParameter("departmentName", departmentName);
        return query.getResultList();
    }

    /**
     * Returns payables for the given department id.
     *
     * <p><strong>Bug fixed:</strong> original query set parameter {@code "departmentId"}
     * but the named query declares {@code :id}.</p>
     *
     * @param id department primary key
     * @return list of matching payables
     */
    public List<Payable> getPayableByDepartmentId(Long id) {
        TypedQuery<Payable> query = em.createNamedQuery("getPayableByDepartmentId", Payable.class);
        query.setParameter("id", id); // fixed: was "departmentId"
        return query.getResultList();
    }

    /**
     * Returns payables for departments at the given location.
     *
     * @param location department location filter
     * @return list of matching payables
     */
    public List<Payable> getPayableByDepartmentLocation(String location) {
        TypedQuery<Payable> query = em.createNamedQuery("getPayableByDepartmentLocation", Payable.class);
        query.setParameter("location", location);
        return query.getResultList();
    }

    /**
     * Returns payables created on the given date.
     *
     * @param createdDate creation date filter
     * @return list of matching payables
     */
    public List<Payable> getPayableByCreatedDate(LocalDateTime createdDate) {
        TypedQuery<Payable> query = em.createNamedQuery("getPayableByCreatedDate", Payable.class);
        query.setParameter("created", createdDate);
        return query.getResultList();
    }
}
