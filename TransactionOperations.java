package com.banking.transaction;

import com.banking.exception.InsufficientBalanceException;

/** Common operations every account must support. */
public interface TransactionOperations {

    void deposit(double amount);

    void withdraw(double amount) throws InsufficientBalanceException;
}
