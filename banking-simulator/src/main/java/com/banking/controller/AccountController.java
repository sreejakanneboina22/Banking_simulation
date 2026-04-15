package com.banking.controller;

import com.banking.dto.AccountResponse;
import com.banking.dto.CreateAccountRequest;
import com.banking.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Account operations.
 * Base path: /api/accounts
 *
 * @RestController = @Controller + @ResponseBody — all methods return JSON automatically.
 * @RequiredArgsConstructor — constructor-injects AccountService (no @Autowired needed).
 * @CrossOrigin — allows browser clients from any origin (for Postman / frontend testing).
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    /**
     * POST /api/accounts
     * Creates a new bank account.
     *
     * @Valid triggers bean validation on CreateAccountRequest.
     * On validation failure, GlobalExceptionHandler returns HTTP 400 with field errors.
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        log.info("POST /api/accounts — creating account for: {}", request.getHolderName());
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/accounts
     * Returns all accounts in the system.
     */
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    /**
     * GET /api/accounts/{accountNumber}
     * Returns details for a specific account.
     * Returns HTTP 404 via AccountNotFoundException if account doesn't exist.
     */
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }

    /**
     * GET /api/accounts/{accountNumber}/balance
     * Returns only the current balance value.
     */
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<Map<String, BigDecimal>> getBalance(@PathVariable String accountNumber) {
        return ResponseEntity.ok(Map.of("balance", accountService.getBalance(accountNumber)));
    }

    /**
     * GET /api/accounts/summary
     * Returns total accounts, active accounts, and total balance across all accounts.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getBankSummary() {
        return ResponseEntity.ok(accountService.getBankSummary());
    }

    /**
     * PUT /api/accounts/{accountNumber}/deactivate
     * Deactivates an account — it can no longer process transactions.
     */
    @PutMapping("/{accountNumber}/deactivate")
    public ResponseEntity<AccountResponse> deactivateAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.deactivateAccount(accountNumber));
    }

    /**
     * PUT /api/accounts/{accountNumber}/reactivate
     * Restores a deactivated account to active status.
     */
    @PutMapping("/{accountNumber}/reactivate")
    public ResponseEntity<AccountResponse> reactivateAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.reactivateAccount(accountNumber));
    }
}
