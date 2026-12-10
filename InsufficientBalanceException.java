package com.banking.exception;

/** Checked exception raised when a withdrawal/transfer violates the available-balance rules. */
public class InsufficientBalanceException extends Exception {

    private static final long serialVersionUID = 1L;

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String toString() {
        return "InsufficientBalanceException: " + getMessage();
    }
}
