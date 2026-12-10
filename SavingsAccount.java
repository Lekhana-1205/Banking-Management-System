package com.banking.account;

import com.banking.customer.Customer;
import com.banking.exception.InsufficientBalanceException;

/** Savings account: the balance may never drop below the minimum balance; earns interest. */
public class SavingsAccount extends Account {

    private double minimumBalance;
    private double interestRate; // annual percentage, e.g. 4.0 = 4 %

    public SavingsAccount(Customer owner, double openingBalance, double minimumBalance, double interestRate) {
        super(owner, openingBalance);
        validateRules(minimumBalance, interestRate);
        if (openingBalance < minimumBalance) {
            throw new IllegalArgumentException("Opening balance must be at least the minimum balance.");
        }
        this.minimumBalance = minimumBalance;
        this.interestRate = interestRate;
    }

    private static void validateRules(double minimumBalance, double interestRate) {
        if (minimumBalance < 0) throw new IllegalArgumentException("Minimum balance cannot be negative.");
        if (interestRate < 0) throw new IllegalArgumentException("Interest rate cannot be negative.");
    }

    public double getMinimumBalance() { return minimumBalance; }

    public void setMinimumBalance(double minimumBalance) {
        validateRules(minimumBalance, interestRate);
        this.minimumBalance = minimumBalance;
    }

    public double getInterestRate() { return interestRate; }

    public void setInterestRate(double interestRate) {
        validateRules(minimumBalance, interestRate);
        this.interestRate = interestRate;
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
                    "Savings account %d: cannot withdraw %.2f; minimum balance %.2f must be maintained (withdrawable %.2f).",
                    getAccountNumber(), amount, minimumBalance, getWithdrawableAmount()));
        }
        debit(amount);
    }

    /** One year of simple interest on the current balance. */
    public double calculateInterest() {
        return getBalance() * interestRate / 100.0;
    }

    @Override
    public String toString() {
        return "SavingsAccount{" + baseDetails() + String.format(", minimumBalance=%.2f, interestRate=%.2f%%", minimumBalance, interestRate) + "}";
    }
}
