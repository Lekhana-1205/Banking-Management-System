package com.banking.exception;

/** Checked exception raised when an account number cannot be found or is invalid. */
public class InvalidAccountException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidAccountException(String message) {
        super(message);
    }

    public InvalidAccountException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String toString() {
        return "InvalidAccountException: " + getMessage();
    }
}
