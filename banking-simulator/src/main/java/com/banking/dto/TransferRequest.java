package com.banking.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class TransferRequest {
    @NotBlank private String fromAccountNumber;
    @NotBlank private String toAccountNumber;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    private String description;
}
