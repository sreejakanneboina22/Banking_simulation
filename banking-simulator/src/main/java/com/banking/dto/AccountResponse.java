package com.banking.dto;

import com.banking.model.Account;
import com.banking.model.AccountType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for Account.
 * Exposes only API-safe fields — internal JPA state and transaction list are excluded.
 */
@Data
public class AccountResponse {
    private Long id;
    private String accountNumber;
    private String holderName;
    private String email;
    private BigDecimal balance;
    private boolean active;
    private AccountType accountType;
    private LocalDateTime createdAt;

    /** Static factory: converts an Account JPA entity to this DTO */
    public static AccountResponse from(Account account) {
        AccountResponse dto = new AccountResponse();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setHolderName(account.getHolderName());
        dto.setEmail(account.getEmail());
        dto.setBalance(account.getBalance());
        dto.setActive(account.isActive());
        dto.setAccountType(account.getAccountType());
        dto.setCreatedAt(account.getCreatedAt());
        return dto;
    }
}
