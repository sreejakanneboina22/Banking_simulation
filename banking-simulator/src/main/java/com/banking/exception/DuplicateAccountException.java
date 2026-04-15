package com.banking.exception;
public class DuplicateAccountException extends RuntimeException {
    public DuplicateAccountException(String m) { super(m); }
}
