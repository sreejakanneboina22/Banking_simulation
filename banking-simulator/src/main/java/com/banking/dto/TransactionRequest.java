package com.banking.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class TransactionRequest {
    @NotBlank(message="Account number is required") private String accountNumber;
    @NotNull(message="Amount required") @DecimalMin("0.01") private BigDecimal amount;
    private String description;
}
