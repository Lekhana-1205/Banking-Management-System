package com.banking.account;

import java.util.concurrent.atomic.AtomicInteger;

import com.banking.customer.Customer;
import com.banking.exception.InsufficientBalanceException;
import com.banking.transaction.TransactionOperations;

/**
 * Abstract parent of all account types. The account number is generated automatically and has
 * no setter. There is no public balance setter either: the balance only changes through
 * deposit() / withdraw().
 * Natural order (Comparable) = account number.
 */
public abstract class Account implements TransactionOperations, Comparable<Account> {

    private static final AtomicInteger NUMBER_GENERATOR = new AtomicInteger(1001);

    private final int accountNumber;
    private final Customer owner;
    private String accountHolder;
    private double balance;

    protected Account(Customer owner, double openingBalance) {
        if (owner == null) {
            throw new IllegalArgumentException("An account must belong to a customer.");
        }
        if (openingBalance < 0 || Double.isNaN(openingBalance) || Double.isInfinite(openingBalance)) {
            throw new IllegalArgumentException("Opening balance must be zero or positive.");
        }
        this.accountNumber = NUMBER_GENERATOR.getAndIncrement();
        this.owner = owner;
        this.accountHolder = owner.getName();
        this.balance = openingBalance;
    }

    public int getAccountNumber() { return accountNumber; }

    public Customer getOwner() { return owner; }

    public String getAccountHolder() { return accountHolder; }

    public void setAccountHolder(String accountHolder) {
        if (accountHolder == null || accountHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name must not be blank.");
        }
        this.accountHolder = accountHolder.trim();
    }

    public double getBalance() { return balance; }

    /** Simple name of the concrete class, e.g. "SavingsAccount". */
    public String getAccountType() { return getClass().getSimpleName(); }

    /** Maximum amount that can be withdrawn right now under this account type's rules. */
    public abstract double getWithdrawableAmount();

    @Override
    public void deposit(double amount) {
        validateAmount(amount);
        balance += amount;
    }

    @Override
    public abstract void withdraw(double amount) throws InsufficientBalanceException;

    /** Reduces the balance; only for subclasses, after they have checked their own rules. */
    protected final void debit(double amount) {
        balance -= amount;
    }

    protected static void validateAmount(double amount) {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Amount must be a positive number but was " + amount);
        }
    }

    /** Common fields, reused by every subclass's toString(). */
    protected String baseDetails() {
        return String.format("accountNumber=%d, holder='%s', balance=%.2f", accountNumber, accountHolder, balance);
    }

    public void displayAccountDetails() {
        System.out.println(this);
    }

    @Override
    public int compareTo(Account other) {
        return Integer.compare(this.accountNumber, other.accountNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        return accountNumber == ((Account) o).accountNumber;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(accountNumber);
    }

    @Override
    public String toString() {
        return "Account{" + baseDetails() + "}";
    }
}
