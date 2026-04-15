package com.banking.exception;

/**
 * Thrown when an account is not found in the database.
 * Maps to HTTP 404 Not Found via GlobalExceptionHandler.
 */
public class AccountNotFoundException extends RuntimeException {

    // Constructor 1 — called with a simple message
    // Example: throw new AccountNotFoundException("Account not found")
    public AccountNotFoundException(String message) {
        super(message);
    }

    // Constructor 2 — called with an ID number
    // Example: throw new AccountNotFoundException(1L)
    public AccountNotFoundException(Long id) {
        super("Account not found with id: " + id);
    }

    // Constructor 3 — called with a field name and value
    // Example: throw new AccountNotFoundException("account_number", "ACC100000001")
    public AccountNotFoundException(String field, String value) {
        super("Account not found with " + field + ": " + value);
    }
}