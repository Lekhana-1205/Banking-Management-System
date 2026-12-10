package com.banking.customer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;

/** A bank customer. The customer ID is generated automatically and can never be changed. */
public class Customer implements Comparable<Customer> {

    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int customerId;
    private String name;
    private String email;
    private String phone;
    private final Set<Integer> accountNumbers = new HashSet<>();

    public Customer(String name, String email, String phone) {
        this.customerId = ID_GENERATOR.getAndIncrement();
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public int getCustomerId() { return customerId; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank.");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Invalid e-mail address: " + email);
        }
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\+?\\d{7,15}")) {
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        }
        this.phone = phone;
    }

    /** Links an account number to this customer (called when the account is registered). */
    public void linkAccount(int accountNumber) {
        accountNumbers.add(accountNumber);
    }

    public Set<Integer> getAccountNumbers() {
        return Collections.unmodifiableSet(new TreeSet<>(accountNumbers));
    }

    public void displayCustomerDetails() {
        System.out.println(this);
    }

    /** Alias used by the UML diagram. */
    public void displayDetails() {
        displayCustomerDetails();
    }

    @Override
    public int compareTo(Customer other) {
        return Integer.compare(this.customerId, other.customerId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        return customerId == ((Customer) o).customerId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(customerId);
    }

    @Override
    public String toString() {
        return "Customer{id=" + customerId + ", name='" + name + "', email='" + email
                + "', phone='" + phone + "', accounts=" + new TreeSet<>(accountNumbers) + "}";
    }
}
