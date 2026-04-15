package com.banking.controller;

import com.banking.dto.TransactionRequest;
import com.banking.dto.TransactionResponse;
import com.banking.dto.TransferRequest;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for all transaction operations: deposit, withdraw, transfer.
 * Base path: /api/transactions
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /api/transactions/deposit
     * Credits money to an account.
     *
     * Sample request body:
     * {
     *   "accountNumber": "ACC100000001",
     *   "amount": 2000.00,
     *   "description": "Salary credit"
     * }
     */
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody TransactionRequest request) {
        log.info("POST /deposit — account: {}, amount: {}",
                request.getAccountNumber(), request.getAmount());
        TransactionResponse response = transactionService.deposit(
                request.getAccountNumber(), request.getAmount(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/transactions/withdraw
     * Debits money from an account.
     * Returns HTTP 400 (InsufficientFundsException) if balance is insufficient.
     *
     * Sample request body:
     * {
     *   "accountNumber": "ACC100000001",
     *   "amount": 500.00,
     *   "description": "ATM withdrawal"
     * }
     */
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody TransactionRequest request) {
        log.info("POST /withdraw — account: {}, amount: {}",
                request.getAccountNumber(), request.getAmount());
        TransactionResponse response = transactionService.withdraw(
                request.getAccountNumber(), request.getAmount(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/transactions/transfer
     * Moves funds from one account to another atomically.
     * Returns HTTP 201 with BOTH transaction legs (TRANSFER_OUT and TRANSFER_IN).
     *
     * Sample request body:
     * {
     *   "fromAccountNumber": "ACC100000001",
     *   "toAccountNumber": "ACC100000002",
     *   "amount": 1500.00,
     *   "description": "Monthly rent"
     * }
     */
    @PostMapping("/transfer")
    public ResponseEntity<List<TransactionResponse>> transfer(
            @Valid @RequestBody TransferRequest request) {
        log.info("POST /transfer — from: {}, to: {}, amount: {}",
                request.getFromAccountNumber(), request.getToAccountNumber(), request.getAmount());
        List<TransactionResponse> responses = transactionService.transfer(
                request.getFromAccountNumber(), request.getToAccountNumber(),
                request.getAmount(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    /**
     * GET /api/transactions
     * Returns all transactions across all accounts, newest first.
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    /**
     * GET /api/transactions/account/{accountNumber}
     * Returns all transactions for a specific account, newest first.
     */
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getAccountTransactions(accountNumber));
    }
}
