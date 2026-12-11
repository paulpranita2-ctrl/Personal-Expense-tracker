package com.pets.model;

/** Monthly spending limit for one category. */
public class Budget {
    private final Category category;
    private double limit;

    public Budget(Category category, double limit) {
        this.category = category;
        this.limit = limit;
    }

    public Category getCategory() { return category; }
    public double getLimit() { return limit; }
    public void setLimit(double limit) { this.limit = limit; }

    public boolean isExceeded(double spent) { return spent > limit; }
}
