package com.carrental.service;

import com.carrental.exception.AuthenticationException;
import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IUserRepository;
import com.carrental.model.*;
import com.carrental.util.PasswordHasher;
import java.util.List;

/** User management and the automatic login generation rule. */
public class UserService {
    /** Generated login: username = first name, password = last name. */
    public record Credentials(String username, String password) { }

    private final IUserRepository users;
    private final AccessPolicy policy;

    public UserService(IUserRepository users, AccessPolicy policy) {
        this.users = users;
        this.policy = policy;
    }

    /** Shows what login a new person will get (used by the registration dialog preview). */
    public Credentials previewCredentials(String firstName, String lastName) {
        return new Credentials(uniqueUsername(User.defaultUsername(firstName)), User.defaultPassword(lastName));
    }

    /** Public self-registration: always creates a customer. */
    public User registerCustomer(String firstName, String lastName, String email, String phone) {
        return create(Role.CUSTOMER, firstName, lastName, email, phone);
    }

    /** Administrator creates a user of any role. */
    public User createUser(User actor, Role role, String firstName, String lastName, String email, String phone) {
        policy.requireAdmin(actor);
        return create(role, firstName, lastName, email, phone);
    }

    private User create(Role role, String firstName, String lastName, String email, String phone) {
        User user = switch (role) {
            case ADMIN -> new Administrator(firstName, lastName, email, phone);
            case MANAGER -> new Manager(firstName, lastName, email, phone);
            case CUSTOMER -> new Customer(firstName, lastName, email, phone);
        };
        user.setUsername(uniqueUsername(User.defaultUsername(firstName)));
        user.setPasswordHash(PasswordHasher.hash(User.defaultPassword(lastName)));
        return users.add(user);
    }

    /** If the first name is taken, a number is appended: Jonas, Jonas2, Jonas3... */
    private String uniqueUsername(String base) {
        String name = base;
        int n = 2;
        while (users.usernameExists(name)) {
            name = base + n++;
        }
        return name;
    }

    public void updateUser(User actor, User user) {
        if (actor.getRole() != Role.ADMIN && actor.getId() != user.getId()) {
            throw new AuthenticationException("You can only edit your own profile.");
        }
        users.update(user);
    }

    public void deleteUser(User actor, int userId) {
        policy.requireAdmin(actor);
        if (actor.getId() == userId) {
            throw new ValidationException("You cannot delete your own account.");
        }
        users.delete(userId);
    }

    public List<User> search(User actor, String text, Role role) {
        policy.requireAdmin(actor);
        return users.search(text, role);
    }

    public User findById(int id) {
        return users.findById(id).orElseThrow(() -> new ValidationException("User not found."));
    }

    public void changeOwnPassword(User actor, String oldPassword, String newPassword) {
        if (!PasswordHasher.verify(oldPassword == null ? "" : oldPassword, users.getPasswordHash(actor.getId()))) {
            throw new AuthenticationException("The current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 3) {
            throw new ValidationException("The new password must have at least 3 characters.");
        }
        users.updatePasswordHash(actor.getId(), PasswordHasher.hash(newPassword));
    }

    /** Administrator resets a password back to the generated one (the last name). */
    public void resetPassword(User actor, int userId) {
        policy.requireAdmin(actor);
        User user = findById(userId);
        users.updatePasswordHash(userId, PasswordHasher.hash(User.defaultPassword(user.getLastName())));
    }
}
