package com.banking.service;

import com.banking.account.Account;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.repository.AccountRepository;
import com.banking.transaction.Transaction;

/** Banking business operations. Every successful operation is recorded in the TransactionService. */
public class AccountService {

    private AccountRepository<Account> repository;
    private TransactionService transactionService;

    public AccountService(AccountRepository<Account> repository, TransactionService transactionService) {
        setRepository(repository);
        setTransactionService(transactionService);
    }

    public AccountRepository<Account> getRepository() { return repository; }

    public void setRepository(AccountRepository<Account> repository) {
        if (repository == null) throw new IllegalArgumentException("Repository must not be null.");
        this.repository = repository;
    }

    public TransactionService getTransactionService() { return transactionService; }

    public void setTransactionService(TransactionService transactionService) {
        if (transactionService == null) throw new IllegalArgumentException("TransactionService must not be null.");
        this.transactionService = transactionService;
    }

    /** Registers an account, links it to its owner and records the opening balance. */
    public void createAccount(Account account) {
        repository.addAccount(account);
        account.getOwner().linkAccount(account.getAccountNumber());
        if (account.getBalance() > 0) {
            transactionService.addTransaction(
                    new Transaction(account.getAccountNumber(), "OPENING_BALANCE", account.getBalance()));
        }
    }

    public Account findAccount(int accountNumber) throws InvalidAccountException {
        Account account = repository.findAccount(accountNumber);
        if (account == null) {
            throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
        }
        return account;
    }

    /** Name used by the UML diagram; same as findAccount. */
    public Account searchAccount(int accountNumber) throws InvalidAccountException {
        return findAccount(accountNumber);
    }

    public void deposit(int accountNumber, double amount) throws InvalidAccountException {
        Account account = findAccount(accountNumber);
        account.deposit(amount);
        transactionService.addTransaction(new Transaction(accountNumber, "DEPOSIT", amount));
    }

    public void withdraw(int accountNumber, double amount)
            throws InvalidAccountException, InsufficientBalanceException {
        Account account = findAccount(accountNumber);
        account.withdraw(amount);
        transactionService.addTransaction(new Transaction(accountNumber, "WITHDRAWAL", amount));
    }

    public void transfer(int fromAccount, int toAccount, double amount)
            throws InvalidAccountException, InsufficientBalanceException {
        transfer(fromAccount, toAccount, amount, "Fund transfer");
    }

    /** Overloaded transfer with remarks. Both accounts are validated before any money moves. */
    public void transfer(int fromAccount, int toAccount, double amount, String remarks)
            throws InvalidAccountException, InsufficientBalanceException {
        Account source = findAccount(fromAccount);
        Account target = findAccount(toAccount);
        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        source.withdraw(amount); // throws if the rules are violated; nothing has changed yet
        try {
            target.deposit(amount);
        } catch (RuntimeException e) {
            source.deposit(amount); // roll back so no money is lost
            throw e;
        }
        transactionService.addTransaction(new Transaction(fromAccount, "TRANSFER_OUT", amount,
                "to " + toAccount + (remarks == null || remarks.isBlank() ? "" : " - " + remarks)));
        transactionService.addTransaction(new Transaction(toAccount, "TRANSFER_IN", amount,
                "from " + fromAccount + (remarks == null || remarks.isBlank() ? "" : " - " + remarks)));
    }

    public void displayAllAccounts() {
        repository.displayAccounts();
    }

    @Override
    public String toString() {
        return "AccountService{" + repository + ", " + transactionService + "}";
    }
}
