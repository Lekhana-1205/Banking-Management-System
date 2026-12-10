package com.banking.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.banking.account.Account;

/** Generic repository for any Account subclass, keyed by account number. */
public class AccountRepository<T extends Account> {

    private final Map<Integer, T> accounts = new HashMap<>();

    public AccountRepository() {
        // starts empty
    }

    public void addAccount(T account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null.");
        }
        if (accounts.putIfAbsent(account.getAccountNumber(), account) != null) {
            throw new IllegalArgumentException("Account " + account.getAccountNumber() + " already exists.");
        }
    }

    /** Returns the matching account, or null if there is none. */
    public T findAccount(int accountNumber) {
        return accounts.get(accountNumber);
    }

    public void deleteAccount(int accountNumber) {
        accounts.remove(accountNumber);
    }

    public boolean exists(int accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    public int size() {
        return accounts.size();
    }

    /** Read-only copy of the stored map. */
    public Map<Integer, T> getAccounts() {
        return Collections.unmodifiableMap(new HashMap<>(accounts));
    }

    /** All accounts in natural order (account number) using Comparable. */
    public List<T> getAllAccountsSorted() {
        List<T> list = new ArrayList<>(accounts.values());
        Collections.sort(list);
        return list;
    }

    public void displayAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("  (no accounts)");
            return;
        }
        for (T account : getAllAccountsSorted()) {
            System.out.println("  " + account);
        }
    }

    @Override
    public String toString() {
        return "AccountRepository{accounts=" + accounts.size() + "}";
    }
}
