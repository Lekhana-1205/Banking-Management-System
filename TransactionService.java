package com.banking.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import com.banking.transaction.Transaction;

/** Keeps the transaction history (List) and the pending transactions (FIFO Queue). */
public class TransactionService {

    private final List<Transaction> transactions = new ArrayList<>();
    private final Queue<Transaction> pendingTransactions = new LinkedList<>();

    public TransactionService() {
        // starts empty
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) throw new IllegalArgumentException("Transaction must not be null.");
        transactions.add(transaction);
    }

    public void displayTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("  (no transactions)");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println("  " + t);
        }
    }

    public void addPendingTransaction(Transaction transaction) {
        if (transaction == null) throw new IllegalArgumentException("Transaction must not be null.");
        pendingTransactions.offer(transaction);
    }

    /** Processes pending transactions in FIFO order (poll) and moves them into the history. */
    public int processTransactions() {
        int processed = 0;
        Transaction next;
        while ((next = pendingTransactions.poll()) != null) {
            System.out.println("  Processing pending -> " + next);
            addTransaction(next);
            processed++;
        }
        return processed;
    }

    /** Sorts the history by amount, ascending (Comparator.comparingDouble). */
    public void sortByAmount() {
        transactions.sort(Comparator.comparingDouble(Transaction::getAmount)
                .thenComparingInt(Transaction::getTransactionId));
    }

    public void sortByAmountDescending() {
        transactions.sort(Transaction.BY_AMOUNT.reversed());
    }

    /** Natural order (Comparable): by transaction ID. */
    public void sortById() {
        Collections.sort(transactions);
    }

    public void sortByDate() {
        transactions.sort(Transaction.BY_DATE);
    }

    public List<Transaction> getTransactionsForAccount(int accountNumber) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getAccountNumber() == accountNumber) result.add(t);
        }
        return result;
    }

    /** Read-only view of the history. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Copy of the pending queue in FIFO order. */
    public List<Transaction> getPendingTransactions() {
        return new ArrayList<>(pendingTransactions);
    }

    @Override
    public String toString() {
        return "TransactionService{history=" + transactions.size() + ", pending=" + pendingTransactions.size() + "}";
    }
}
