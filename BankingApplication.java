package com.banking.main;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.banking.account.Account;
import com.banking.account.CurrentAccount;
import com.banking.account.SalaryAccount;
import com.banking.account.SavingsAccount;
import com.banking.customer.Customer;
import com.banking.repository.AccountRepository;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;
import com.banking.transaction.Transaction;
import com.banking.util.TransactionReport;

/** Console demo covering normal, boundary and failure scenarios. */
public class BankingApplication {

    /** A scenario that may throw any checked exception. */
    private interface BankAction {
        void run() throws Exception;
    }

    private BankingApplication() {
        // entry-point class only
    }

    @Override
    public String toString() {
        return "BankingApplication{demo entry point}";
    }

    private static void scenario(String title, BankAction action) {
        System.out.println("\n>> " + title);
        try {
            action.run();
            System.out.println("   OK");
        } catch (Exception e) {
            System.out.println("   REJECTED: " + e);
        } finally {
            System.out.println("   (scenario finished)");
        }
    }

    public static void main(String[] args) {
        Customer alice = new Customer("Alice Rao", "alice@example.com", "+919876543210");
        Customer bob = new Customer("Bob Khan", "bob@example.com", "9123456789");

        SavingsAccount savings = new SavingsAccount(alice, 15000, 1000, 4.0);
        CurrentAccount current = new CurrentAccount(bob, 5000, 10000);
        SalaryAccount salary = new SalaryAccount(alice, 20000, 0);

        AccountRepository<Account> repository = new AccountRepository<>();
        TransactionService transactionService = new TransactionService();
        AccountService service = new AccountService(repository, transactionService);

        service.createAccount(savings);
        service.createAccount(current);
        service.createAccount(salary);

        System.out.println("=== CUSTOMERS ===");
        alice.displayCustomerDetails();
        bob.displayCustomerDetails();
        System.out.println("=== ACCOUNTS ===");
        service.displayAllAccounts();

        final int s = savings.getAccountNumber();
        final int c = current.getAccountNumber();
        final int p = salary.getAccountNumber();

        scenario("Deposit 2500 into savings", () -> service.deposit(s, 2500));
        scenario("Reject deposit of 0", () -> service.deposit(s, 0));
        scenario("Reject negative deposit", () -> service.deposit(s, -50));
        scenario("Withdraw 3000 from savings", () -> service.withdraw(s, 3000));
        scenario("Reject savings withdrawal below minimum balance", () -> service.withdraw(s, 20000));
        scenario("Reject withdrawal of 0", () -> service.withdraw(p, 0));
        scenario("Current account overdraft within limit (withdraw 12000 of 5000)", () -> service.withdraw(c, 12000));
        scenario("Reject current withdrawal beyond overdraft", () -> service.withdraw(c, 5000));
        scenario("Transfer 4000 salary -> savings", () -> service.transfer(p, s, 4000));
        scenario("Transfer 1500 savings -> current with remarks", () -> service.transfer(s, c, 1500, "Rent share"));
        scenario("Reject transfer to a non-existent account", () -> service.transfer(s, 999999, 100));
        scenario("Reject withdrawal from a non-existent account", () -> service.withdraw(424242, 100));
        scenario("Reject transfer to the same account", () -> service.transfer(s, s, 100));

        System.out.println("\n=== INTEREST ===");
        System.out.printf("  Annual interest on savings %d: %.2f%n", s, savings.calculateInterest());

        System.out.println("\n=== PENDING QUEUE (FIFO) ===");
        transactionService.addPendingTransaction(new Transaction(s, "SCHEDULED_PAYMENT", 300, "first in queue"));
        transactionService.addPendingTransaction(new Transaction(c, "SCHEDULED_PAYMENT", 150, "second in queue"));
        System.out.println("  Processed: " + transactionService.processTransactions());

        System.out.println("\n=== ACCOUNTS: natural order (account number) ===");
        service.displayAllAccounts();
        System.out.println("=== ACCOUNTS: Comparator - highest balance first ===");
        List<Account> byBalance = new ArrayList<>(repository.getAllAccountsSorted());
        byBalance.sort(Comparator.comparingDouble(Account::getBalance).reversed());
        byBalance.forEach(a -> System.out.println("  " + a));

        System.out.println("\n=== TRANSACTIONS: by ID (natural) ===");
        transactionService.sortById();
        transactionService.displayTransactions();
        System.out.println("=== TRANSACTIONS: by amount (ascending Comparator) ===");
        transactionService.sortByAmount();
        transactionService.displayTransactions();

        System.out.println("\n=== REPORT ===");
        new TransactionReport().generateReport(transactionService.getTransactions());
    }
}
