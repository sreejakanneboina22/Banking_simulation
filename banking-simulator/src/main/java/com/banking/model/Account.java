package com.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity representing a bank account.
 *
 * Lombok annotations used:
 *   @Data            - generates getters, setters, equals, hashCode, toString
 *   @Builder         - enables builder pattern for clean object construction
 *   @NoArgsConstructor - required by JPA (no-arg constructor)
 *   @AllArgsConstructor - required by @Builder
 */
@Entity
@Table(name = "accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Unique account number — format: ACC + 9 digits, generated in AccountService */
    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "holder_name", nullable = false, length = 100)
    private String holderName;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    /** Controls whether this account can process transactions */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    /** Set automatically via @PrePersist — never manually assigned */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Bidirectional one-to-many relationship.
     * mappedBy = "account" means Transaction.account owns the foreign key.
     * cascade = ALL: persisting/deleting an account cascades to its transactions.
     * fetch = LAZY: transactions are NOT loaded unless explicitly accessed (performance).
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude  // Prevents infinite loop in Lombok-generated toString()
    private List<Transaction> transactions = new ArrayList<>();

    /** Lifecycle callback: runs just before the first INSERT into the database */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
