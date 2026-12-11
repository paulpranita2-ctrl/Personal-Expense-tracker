package com.pets.model;

import java.time.LocalDate;

/**
 * Abstract base class for every money movement.
 * Fields are private (encapsulation) and exposed only through getters.
 */
public abstract class Transaction implements Reportable, Comparable<Transaction> {
    private final int id;
    private double amount;
    private LocalDate date;
    private String description;
    private Category category;

    protected Transaction(int id, double amount, LocalDate date, String description, Category category) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.description = description;
        this.category = category;
    }

    /** "EXPENSE" or "INCOME" - decided by each subclass. */
    public abstract String getType();

    /** Negative for expense, positive for income (polymorphism). */
    public abstract double getSignedAmount();

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }

    public void setAmount(double amount) { this.amount = amount; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(Category category) { this.category = category; }

    /** One CSV line used by the file store. Commas in the text are replaced. */
    public String toCsv() {
        return id + "," + getType() + "," + amount + "," + date + "," + category + ","
                + description.replace(",", ";");
    }

    @Override
    public String toReportLine() {
        return String.format("%-10s %-8s %-14s %10.2f  %s", date, getType(), category, amount, description);
    }

    @Override
    public int compareTo(Transaction other) {
        return other.date.compareTo(this.date); // newest first
    }

    @Override
    public String toString() {
        return getType() + "#" + id + " " + amount;
    }
}
