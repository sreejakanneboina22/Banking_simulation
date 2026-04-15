package com.banking.repository;

import com.banking.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Account entities.
 *
 * JpaRepository<Account, Long> provides free CRUD methods:
 *   save(), findById(), findAll(), deleteById(), count(), existsById(), etc.
 *
 * Spring Data generates SQL from method names automatically.
 * Custom JPQL queries use @Query annotation.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Find account by its unique account number.
     * Spring Data generates: SELECT * FROM accounts WHERE account_number = ?
     *
     * @param accountNumber the ACC+9digit identifier
     * @return Optional.empty() if not found — avoids NullPointerException
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Check whether an account number already exists (for duplicate prevention).
     * Spring Data generates: SELECT COUNT(*) > 0 WHERE account_number = ?
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * Fetch all currently active accounts.
     * Spring Data generates: SELECT * FROM accounts WHERE active = true
     */
    List<Account> findByActiveTrue();

    /**
     * Custom JPQL query: find all accounts where balance is below a threshold.
     * Used by AlertService to trigger low-balance notifications.
     *
     * @param threshold the balance threshold value
     * @return list of accounts with balance < threshold
     */
    @Query("SELECT a FROM Account a WHERE a.balance < :threshold AND a.active = true")
    List<Account> findAccountsBelowBalanceThreshold(@Param("threshold") BigDecimal threshold);

    /**
     * Find account by email address (used for duplicate email check).
     */
    Optional<Account> findByEmail(String email);
}
