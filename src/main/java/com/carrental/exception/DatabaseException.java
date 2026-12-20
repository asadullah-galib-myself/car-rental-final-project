package com.carrental.exception;

/** Unchecked wrapper for database failures, so the UI never sees raw SQL errors. */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
