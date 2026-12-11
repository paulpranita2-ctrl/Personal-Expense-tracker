package com.pets.exception;

/** Thrown when user input for a transaction is not acceptable. */
public class InvalidTransactionException extends Exception {
    public InvalidTransactionException(String message) { super(message); }
}
