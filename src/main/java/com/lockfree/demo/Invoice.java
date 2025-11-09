package com.lockfree.demo;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents an invoice for demonstration purposes.
 * This is a simple POJO (Plain Old Java Object) used to show
 * how the lock-free stack can handle real-world objects.
 */
public class Invoice {
    private final String id;
    private final String customerName;
    private final double amount;
    private final LocalDate date;

    /**
     * Creates a new invoice with the specified details.
     *
     * @param id           the unique identifier for this invoice
     * @param customerName the name of the customer
     * @param amount       the invoice amount
     * @param date         the invoice date
     */
    public Invoice(String id, String customerName, double amount, LocalDate date) {
        this.id = id;
        this.customerName = customerName;
        this.amount = amount;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return Double.compare(invoice.amount, amount) == 0 &&
                Objects.equals(id, invoice.id) &&
                Objects.equals(customerName, invoice.customerName) &&
                Objects.equals(date, invoice.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerName, amount, date);
    }

    @Override
    public String toString() {
        return String.format("Invoice{id='%s', customer='%s', amount=$%.2f, date=%s}",
                id, customerName, amount, date);
    }
}
