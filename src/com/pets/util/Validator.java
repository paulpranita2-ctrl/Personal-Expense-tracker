package com.pets.util;

import com.pets.exception.InvalidTransactionException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Static helpers that check raw text typed by the user. */
public final class Validator {
    private Validator() { }

    public static double parseAmount(String text) throws InvalidTransactionException {
        if (text == null || text.isBlank()) throw new InvalidTransactionException("Amount is required.");
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidTransactionException("Amount must be a number.");
        }
        if (value <= 0) throw new InvalidTransactionException("Amount must be greater than zero.");
        if (value > 10_000_000) throw new InvalidTransactionException("Amount is too large.");
        return value;
    }

    public static LocalDate parseDate(String text) throws InvalidTransactionException {
        try {
            LocalDate d = LocalDate.parse(text.trim());
            if (d.isAfter(LocalDate.now())) throw new InvalidTransactionException("Date cannot be in the future.");
            return d;
        } catch (DateTimeParseException e) {
            throw new InvalidTransactionException("Date must be in YYYY-MM-DD format.");
        }
    }

    public static String checkDescription(String text) throws InvalidTransactionException {
        if (text == null || text.isBlank()) throw new InvalidTransactionException("Description is required.");
        if (text.length() > 100) throw new InvalidTransactionException("Description must be under 100 characters.");
        return text.trim();
    }
}
