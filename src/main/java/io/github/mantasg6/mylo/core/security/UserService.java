package io.github.mantasg6.mylo.core.security;

import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;

/**
 * Maps a signed-in identity from the auth provider to the local User id.
 *
 */
@Slf4j
@Service
public class UserService {

    /** Tables whose rows belong to a User through their {@code user_id} column. */
    private static final List<String> OWNED_TABLES =
            List.of("workspaces", "widgets", "goals", "goal_widgets", "progress");

    private final UserRepository repository;
    private final EntityManager entityManager;
    private final TransactionTemplate newTransaction;

    public UserService(UserRepository repository, EntityManager entityManager,
            PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.entityManager = entityManager;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Get the local id of the User with this identity, creating the User on first sign-in.
     *
     * @param issuer Issuer of the token ({@code iss}).
     * @param subject Subject of the token ({@code sub}).
     * @return Local User id.
     */
    public UUID resolve(String issuer, String subject) {
        return repository.findByIssuerAndSubject(issuer, subject)
                .map(User::getId)
                .orElseGet(() -> create(issuer, subject));
    }

    private UUID create(String issuer, String subject) {
        try {
            return newTransaction.execute(status -> createUser(issuer, subject));
        } catch (DataIntegrityViolationException e) {
            // Another request signed the same User up first.
            return repository.findByIssuerAndSubject(issuer, subject).orElseThrow(() -> e).getId();
        }
    }

    private UUID createUser(String issuer, String subject) {
        boolean first = repository.count() == 0;
        User user = repository.saveAndFlush(new User(issuer, subject));
        if (first) {
            claimUnownedData(user.getId());
        }
        return user.getId();
    }

    /**
     * Data created before sign-in existed has no owner. The first User to sign up gets it.
     */
    private void claimUnownedData(UUID userId) {
        for (String table : OWNED_TABLES) {
            int rows = entityManager
                    .createNativeQuery("update " + table + " set user_id = :userId where user_id is null")
                    .setParameter("userId", userId)
                    .executeUpdate();
            if (rows > 0) {
                log.info("Gave {} unowned rows of {} to the first User", rows, table);
            }
        }
    }
}
