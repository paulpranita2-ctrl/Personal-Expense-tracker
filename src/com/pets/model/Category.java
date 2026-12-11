package com.pets.model;

/** Fixed list of categories a transaction can belong to. */
public enum Category {
    FOOD, TRANSPORT, RENT, SHOPPING, BILLS, HEALTH, EDUCATION, ENTERTAINMENT, SALARY, OTHER;

    public static Category fromText(String text) {
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(text.trim())) return c;
        }
        return OTHER;
    }
}
