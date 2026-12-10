package com.banking.account;

import com.banking.customer.Customer;
import com.banking.exception.InsufficientBalanceException;

/** Current account: the balance may go negative, but never beyond the overdraft limit. */
public class CurrentAccount extends Account {

    private double overdraftLimit;

    public CurrentAccount(Customer owner, double openingBalance, double overdraftLimit) {
        super(owner, openingBalance);
        validateLimit(overdraftLimit);
        this.overdraftLimit = overdraftLimit;
    }

    private static void validateLimit(double overdraftLimit) {
        if (overdraftLimit < 0) throw new IllegalArgumentException("Overdraft limit cannot be negative.");
    }

    public double getOverdraftLimit() { return overdraftLimit; }

    public void setOverdraftLimit(double overdraftLimit) {
        validateLimit(overdraftLimit);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public double getWithdrawableAmount() {
        return getBalance() + overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        validateAmount(amount);
        if (amount > getWithdrawableAmount() + 1e-9) {
            throw new InsufficientBalanceException(String.format(
                    "Current account %d: cannot withdraw %.2f; overdraft limit %.2f would be exceeded (withdrawable %.2f).",
                    getAccountNumber(), amount, overdraftLimit, getWithdrawableAmount()));
        }
        debit(amount);
    }

    @Override
    public String toString() {
        return "CurrentAccount{" + baseDetails() + String.format(", overdraftLimit=%.2f", overdraftLimit) + "}";
    }
}
