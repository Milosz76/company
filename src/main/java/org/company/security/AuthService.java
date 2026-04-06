package org.company.security;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.company.cdi.Logged;
import org.company.model.AppUser;
import org.company.model.Role;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service bean handling user registration, password management and
 * user lookup for the JAAS / Quarkus Security JPA identity store.
 *
 * <p>All mutating operations are {@link Transactional} and wrapped
 * with the {@link Logged} CDI interceptor so every action is audit-logged
 * with the caller's identity and execution time.</p>
 *
 * <h3>Password policy</h3>
 * <p>Passwords are hashed using BCrypt (work-factor 10) via
 * {@link BcryptUtil#bcryptHash(String)}.  Plain-text passwords are
 * <em>never</em> stored.</p>
 */
@ApplicationScoped
@Logged
public class AuthService {

    private static final Logger log = Logger.getLogger(AuthService.class.getName());

    @PersistenceContext
    private EntityManager em;

    /**
     * Registers a new user account.
     *
     * @param username  desired login name; must be unique
     * @param plainPassword  raw password (will be BCrypt-hashed before storing)
     * @param role      the {@link Role} to assign to the new account
     * @return the persisted {@link AppUser}
     * @throws BadRequestException if the username is already taken
     */
    @Transactional
    public AppUser register(String username, String plainPassword, Role role) {
        if (findByUsername(username) != null) {
            throw new BadRequestException("Username '" + username + "' is already taken");
        }
        String hashed = BcryptUtil.bcryptHash(plainPassword);
        AppUser user = new AppUser(username, hashed, role.getValue());
        em.persist(user);
        em.flush();
        log.info("Registered new user: " + username + " with role " + role.getValue());
        return user;
    }

    /**
     * Changes the password for an existing account.
     *
     * <p>{@code em.flush()} writes the change to the database within the current
     * transaction, and {@code em.clear()} evicts the L1 cache so that subsequent
     * calls to {@link #findByUsername} issue a fresh SQL query and see the updated
     * hash rather than the cached pre-change entity.</p>
     *
     * @param username     the account to update
     * @param newPlainPassword  the new raw password (will be BCrypt-hashed)
     * @throws NotFoundException if no account with the given username exists
     */
    @Transactional
    public void changePassword(String username, String newPlainPassword) {
        AppUser user = findByUsername(username);
        if (user == null) {
            throw new NotFoundException("User '" + username + "' not found");
        }
        user.setPassword(BcryptUtil.bcryptHash(newPlainPassword));
        em.merge(user);
        em.flush();
        em.clear();
        log.info("Password changed for user: " + username);
    }

    /**
     * Activates or deactivates a user account.
     *
     * @param username the account to update
     * @param active   {@code true} to enable, {@code false} to disable
     * @throws NotFoundException if no account with the given username exists
     */
    @Transactional
    public void setActive(String username, boolean active) {
        AppUser user = findByUsername(username);
        if (user == null) {
            throw new NotFoundException("User '" + username + "' not found");
        }
        user.setActive(active);
        em.merge(user);
        log.info("User " + username + " active=" + active);
    }

    /**
     * Finds a user by username (exact, case-sensitive match).
     *
     * @param username the login name to search for
     * @return the matching {@link AppUser}, or {@code null} if not found
     */
    public AppUser findByUsername(String username) {
        try {
            return em.createNamedQuery("AppUser.findByUsername", AppUser.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    /**
     * Returns all registered user accounts.
     *
     * @return list of {@link AppUser} (may be empty)
     */
    public List<AppUser> findAll() {
        return em.createNamedQuery("AppUser.findAll", AppUser.class).getResultList();
    }

    /**
     * Deletes a user account permanently.
     *
     * @param username the account to delete
     * @throws NotFoundException if no account with the given username exists
     */
    @Transactional
    public void deleteUser(String username) {
        AppUser user = findByUsername(username);
        if (user == null) {
            throw new NotFoundException("User '" + username + "' not found");
        }
        em.remove(em.contains(user) ? user : em.merge(user));
        log.info("Deleted user: " + username);
    }
}
