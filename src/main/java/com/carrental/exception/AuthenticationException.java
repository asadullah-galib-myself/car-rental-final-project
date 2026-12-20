package com.carrental.exception;

/** Thrown when login fails. */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
