package com.banking.account;

import com.banking.customer.Customer;
import com.banking.exception.InsufficientBalanceException;

/**
 * Salary account. Assumption documented for the exercise: a salary account normally needs no
 * minimum balance (default 0), but one can be configured; withdrawals may never go below it.
 */
public class SalaryAccount extends Account {

    private double minimumBalance;

    public SalaryAccount(Customer owner, double openingBalance) {
        this(owner, openingBalance, 0.0);
    }

    public SalaryAccount(Customer owner, double openingBalance, double minimumBalance) {
        super(owner, openingBalance);
        validateMinimum(minimumBalance);
        if (openingBalance < minimumBalance) {
            throw new IllegalArgumentException("Opening balance must be at least the minimum balance.");
        }
        this.minimumBalance = minimumBalance;
    }

    private static void validateMinimum(double minimumBalance) {
        if (minimumBalance < 0) throw new IllegalArgumentException("Minimum balance cannot be negative.");
    }

    public double getMinimumBalance() { return minimumBalance; }

    public void setMinimumBalance(double minimumBalance) {
        validateMinimum(minimumBalance);
        this.minimumBalance = minimumBalance;
    }

    @Override
    public double getWithdrawableAmount() {
        return Math.max(0, getBalance() - minimumBalance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        validateAmount(amount);
        if (amount > getWithdrawableAmount() + 1e-9) {
            throw new InsufficientBalanceException(String.format(
                    "Salary account %d: cannot withdraw %.2f; only %.2f is available.",
                    getAccountNumber(), amount, getWithdrawableAmount()));
        }
        debit(amount);
    }

    @Override
    public String toString() {
        return "SalaryAccount{" + baseDetails() + String.format(", minimumBalance=%.2f", minimumBalance) + "}";
    }
}
