package com.banking.repository;

import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for Transaction entities.
 *
 * Provides CRUD + custom query methods for the transactions table.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Fetch all transactions for a specific account, newest first.
     * Spring Data generates: SELECT * FROM transactions WHERE account_id = ? ORDER BY timestamp DESC
     *
     * @param accountId the primary key of the account
     */
    List<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId);

    /**
     * Fetch all transactions of a specific type for an account.
     * Used for filtered reporting (e.g., deposits only).
     */
    List<Transaction> findByAccountIdAndTypeOrderByTimestampDesc(Long accountId, TransactionType type);

    /**
     * Custom JPQL: count how many transactions an account has.
     * Useful for summary reports.
     */
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.account.id = :accountId")
    long countByAccountId(@Param("accountId") Long accountId);

    /**
     * Custom JPQL: fetch transactions within a date range for an account.
     * Used for date-filtered statement generation.
     */
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId " +
           "AND t.timestamp BETWEEN :from AND :to ORDER BY t.timestamp DESC")
    List<Transaction> findByAccountIdAndDateRange(
            @Param("accountId") Long accountId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /**
     * Fetch all transactions ordered by timestamp descending (bank-wide view).
     */
    List<Transaction> findAllByOrderByTimestampDesc();
}
