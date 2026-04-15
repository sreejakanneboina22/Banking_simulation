package com.banking.config;

import com.banking.model.*;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Seeds the H2 database with 3 sample accounts + sample transactions on every startup.
 *
 * CommandLineRunner.run() is called automatically by Spring Boot after the application
 * context is fully initialized — ideal for database pre-population.
 *
 * This class is idempotent: if accounts already exist (e.g., app restarted within session),
 * it skips seeding so data is not duplicated.
 *
 * Sample accounts created:
 *   ACC100000001 — Alice Johnson  (SAVINGS,  Rs. 15,000) — healthy balance
 *   ACC100000002 — Bob Smith      (CHECKING, Rs. 8,500)  — healthy balance
 *   ACC100000003 — Carol Williams (CURRENT,  Rs. 450)    — below threshold, triggers alert
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            log.info("[DataInitializer] Accounts already exist — skipping seed data.");
            return;
        }

        log.info("[DataInitializer] Seeding sample accounts and transactions...");

        // ── Account 1: SAVINGS ────────────────────────────────────────────────
        Account alice = accountRepository.save(Account.builder()
                .accountNumber("ACC100000001")
                .holderName("Alice Johnson")
                .email("alice@example.com")
                .balance(new BigDecimal("15000.00"))
                .accountType(AccountType.SAVINGS)
                .active(true)
                .build());

        // ── Account 2: CHECKING ───────────────────────────────────────────────
        Account bob = accountRepository.save(Account.builder()
                .accountNumber("ACC100000002")
                .holderName("Bob Smith")
                .email("bob@example.com")
                .balance(new BigDecimal("8500.00"))
                .accountType(AccountType.CHECKING)
                .active(true)
                .build());

        // ── Account 3: CURRENT (low balance — will trigger alert on startup) ─
        Account carol = accountRepository.save(Account.builder()
                .accountNumber("ACC100000003")
                .holderName("Carol Williams")
                .email("carol@example.com")
                .balance(new BigDecimal("450.00"))
                .accountType(AccountType.CURRENT)
                .active(true)
                .build());

        // ── Alice's transaction history ───────────────────────────────────────
        saveTx(alice, TransactionType.DEPOSIT, TransactionStatus.SUCCESS,
                "20000.00", "0.00", "20000.00", "Opening deposit", -30);
        saveTx(alice, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS,
                "5000.00", "20000.00", "15000.00", "Monthly household expenses", -15);

        // ── Bob's transaction history ─────────────────────────────────────────
        saveTx(bob, TransactionType.DEPOSIT, TransactionStatus.SUCCESS,
                "10000.00", "0.00", "10000.00", "Opening deposit", -25);
        saveTx(bob, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS,
                "1500.00", "10000.00", "8500.00", "Rent payment", -10);

        // ── Carol's transaction history ───────────────────────────────────────
        saveTx(carol, TransactionType.DEPOSIT, TransactionStatus.SUCCESS,
                "1000.00", "0.00", "1000.00", "Opening deposit", -20);
        saveTx(carol, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS,
                "550.00", "1000.00", "450.00", "Utility bills", -5);
        // Record a failed attempt — demonstrates FAILED transaction logging
        saveTx(carol, TransactionType.WITHDRAWAL, TransactionStatus.FAILED,
                "600.00", "450.00", "450.00", "FAILED: Insufficient funds", -2);

        log.info("[DataInitializer] Seeded successfully. Accounts: {} / {} / {}",
                alice.getAccountNumber(), bob.getAccountNumber(), carol.getAccountNumber());
        log.info("[DataInitializer] GET http://localhost:8080/api/accounts to see all accounts.");
    }

    /** Helper: builds and persists a Transaction with a specific timestamp. */
    private void saveTx(Account account, TransactionType type, TransactionStatus status,
                         String amount, String before, String after,
                         String description, int daysAgo) {
        transactionRepository.save(Transaction.builder()
                .account(account)
                .type(type)
                .status(status)
                .amount(new BigDecimal(amount))
                .balanceBefore(new BigDecimal(before))
                .balanceAfter(new BigDecimal(after))
                .description(description)
                .timestamp(LocalDateTime.now().plusDays(daysAgo))
                .build());
    }
}
