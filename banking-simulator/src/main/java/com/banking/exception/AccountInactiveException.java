package com.banking.exception;
public class AccountInactiveException extends RuntimeException {
    public AccountInactiveException(String accountNumber) {
        super("Account " + accountNumber + " is inactive and cannot process transactions.");
    }
}
