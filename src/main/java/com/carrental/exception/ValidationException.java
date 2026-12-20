package com.carrental.exception;

/** Thrown when user input or a business rule is invalid. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
