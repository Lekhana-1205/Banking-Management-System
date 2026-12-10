package com.banking.transaction;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One entry in the transaction history. A transaction is an audit record, so it is
 * deliberately immutable: it has getters only and its ID is generated automatically.
 * Natural order (Comparable) = transactionId; alternative orders are the Comparators below.
 */
public class Transaction implements Comparable<Transaction> {

    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Alternative ordering: by amount (ties broken by ID so the order is deterministic). */
    public static final Comparator<Transaction> BY_AMOUNT =
            Comparator.comparingDouble(Transaction::getAmount).thenComparingInt(Transaction::getTransactionId);

    /** Alternative ordering: by date/time (ties broken by ID). */
    public static final Comparator<Transaction> BY_DATE =
            Comparator.comparing(Transaction::getTransactionDate).thenComparingInt(Transaction::getTransactionId);

    private final int transactionId;
    private final int accountNumber;
    private final String transactionType;
    private final double amount;
    private final LocalDateTime transactionDate;
    private final String remarks;

    public Transaction(int accountNumber, String transactionType, double amount) {
        this(accountNumber, transactionType, amount, "");
    }

    public Transaction(int accountNumber, String transactionType, double amount, String remarks) {
        if (transactionType == null || transactionType.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction type must not be blank.");
        }
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Transaction amount must be a positive number.");
        }
        this.transactionId = ID_GENERATOR.getAndIncrement();
        this.accountNumber = accountNumber;
        this.transactionType = transactionType.trim();
        this.amount = amount;
        this.transactionDate = LocalDateTime.now();
        this.remarks = remarks == null ? "" : remarks.trim();
    }

    public int getTransactionId() { return transactionId; }

    public int getAccountNumber() { return accountNumber; }

    public String getTransactionType() { return transactionType; }

    public double getAmount() { return amount; }

    public LocalDateTime getTransactionDate() { return transactionDate; }

    public String getRemarks() { return remarks; }

    @Override
    public int compareTo(Transaction other) {
        return Integer.compare(this.transactionId, other.transactionId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        return transactionId == ((Transaction) o).transactionId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(transactionId);
    }

    @Override
    public String toString() {
        return String.format("Transaction{id=%d, account=%d, type=%s, amount=%.2f, date=%s%s}",
                transactionId, accountNumber, transactionType, amount, transactionDate.format(FORMAT),
                remarks.isEmpty() ? "" : ", remarks='" + remarks + "'");
    }
}
