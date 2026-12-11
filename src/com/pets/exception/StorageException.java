package com.pets.exception;

/** Thrown when data files cannot be read or written. */
public class StorageException extends Exception {
    public StorageException(String message, Throwable cause) { super(message, cause); }
}
