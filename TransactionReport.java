package com.banking.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.banking.transaction.Transaction;

/** Writes the transaction history to a text file (try-with-resources, IOException handled). */
public class TransactionReport {

    private String fileName;

    public TransactionReport() {
        this("transactions.txt");
    }

    public TransactionReport(String fileName) {
        setFileName(fileName);
    }

    public String getFileName() { return fileName; }

    public void setFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name must not be blank.");
        }
        this.fileName = fileName.trim();
    }

    /** Writes the report to the configured file. Returns true on success. */
    public boolean generateReport(List<? extends Transaction> transactions) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("TRANSACTION REPORT (" + transactions.size() + " transactions)");
            writer.println("------------------------------------------------------------");
            for (Transaction t : transactions) {
                writer.println(t);
            }
            System.out.println("  Report written to " + fileName);
            return true;
        } catch (IOException e) {
            System.out.println("  Could not write report '" + fileName + "': " + e.getMessage());
            return false;
        }
    }

    @Override
    public String toString() {
        return "TransactionReport{fileName='" + fileName + "'}";
    }
}
