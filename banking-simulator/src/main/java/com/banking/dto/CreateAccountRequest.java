package com.banking.dto;

import com.banking.model.AccountType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Request DTO for creating a new account.
 *
 * DTOs (Data Transfer Objects) decouple the API contract from the internal
 * JPA entity. This prevents exposing internal fields like 'id', 'createdAt',
 * or the transactions list through the API.
 *
 * @Valid on the controller method triggers all constraint annotations below.
 */
@Data
public class CreateAccountRequest {

    @NotBlank(message = "Holder name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String holderName;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotNull(message = "Initial balance is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Initial balance cannot be negative")
    private BigDecimal initialBalance;

    @NotNull(message = "Account type is required (SAVINGS, CHECKING, or CURRENT)")
    private AccountType accountType;
}
