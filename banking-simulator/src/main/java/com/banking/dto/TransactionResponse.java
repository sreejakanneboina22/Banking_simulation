package com.banking.dto;

import com.banking.model.Transaction;
import com.banking.model.TransactionStatus;
import com.banking.model.TransactionType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Response DTO for Transaction — API-safe view of a transaction record. */
@Data
public class TransactionResponse {
    private Long id;
    private String accountNumber;
    private TransactionType type;
    private TransactionStatus status;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String description;
    private LocalDateTime timestamp;

    /** Static factory: converts a Transaction JPA entity to this DTO */
    public static TransactionResponse from(Transaction tx) {
        TransactionResponse dto = new TransactionResponse();
        dto.setId(tx.getId());
        dto.setAccountNumber(tx.getAccount().getAccountNumber());
        dto.setType(tx.getType());
        dto.setStatus(tx.getStatus());
        dto.setAmount(tx.getAmount());
        dto.setBalanceBefore(tx.getBalanceBefore());
        dto.setBalanceAfter(tx.getBalanceAfter());
        dto.setDescription(tx.getDescription());
        dto.setTimestamp(tx.getTimestamp());
        return dto;
    }
}
