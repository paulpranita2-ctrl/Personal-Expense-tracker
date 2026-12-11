package com.pets.model;

import java.time.LocalDate;

public class Income extends Transaction {
    public Income(int id, double amount, LocalDate date, String description, Category category) {
        super(id, amount, date, description, category);
    }

    @Override
    public String getType() { return "INCOME"; }

    @Override
    public double getSignedAmount() { return getAmount(); }
}
