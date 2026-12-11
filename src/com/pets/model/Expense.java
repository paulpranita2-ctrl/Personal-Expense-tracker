package com.pets.model;

import java.time.LocalDate;

public class Expense extends Transaction {
    private String paymentMode;

    public Expense(int id, double amount, LocalDate date, String description, Category category) {
        this(id, amount, date, description, category, "CASH");
    }

    public Expense(int id, double amount, LocalDate date, String description, Category category, String paymentMode) {
        super(id, amount, date, description, category);
        this.paymentMode = paymentMode;
    }

    public String getPaymentMode() { return paymentMode; }

    @Override
    public String getType() { return "EXPENSE"; }

    @Override
    public double getSignedAmount() { return -getAmount(); }

    @Override
    public String toReportLine() {
        return super.toReportLine() + " [" + paymentMode + "]";
    }
}
