package com.banking.model;

/** Represents the type of a financial transaction. */
public enum TransactionType {
    DEPOSIT,       // Money credited into this account
    WITHDRAWAL,    // Money debited from this account
    TRANSFER_OUT,  // Debit leg of a transfer (the sender's record)
    TRANSFER_IN    // Credit leg of a transfer (the receiver's record)
}
