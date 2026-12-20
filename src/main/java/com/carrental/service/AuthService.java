package com.carrental.service;

import com.carrental.exception.AuthenticationException;
import com.carrental.interfaces.IUserRepository;
import com.carrental.model.User;
import com.carrental.util.PasswordHasher;

public class AuthService {
    private static final String INVALID = "Invalid username or password.";
    private final IUserRepository users;

    public AuthService(IUserRepository users) {
        this.users = users;
    }

    /** Returns the user for valid credentials, otherwise throws AuthenticationException. */
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Enter both username and password.");
        }
        User user = users.findByUsername(username.trim()).orElseThrow(() -> new AuthenticationException(INVALID));
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException(INVALID);
        }
        return user;
    }
}
