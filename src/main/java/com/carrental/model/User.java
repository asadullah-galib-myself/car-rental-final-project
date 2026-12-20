package com.carrental.model;

import com.carrental.util.Validator;

/** Base class of all system users. Setters validate their input. */
public abstract class User {
    private int id;
    private String firstName;
    private String lastName;
    private String username;
    private String passwordHash;
    private String email;
    private String phone;

    protected User(String firstName, String lastName, String email, String phone) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
    }

    public abstract Role getRole();

    /** Human readable description of what this role may do. */
    public abstract String getRolePermissions();

    /** Role specific, one-line description of the user. */
    public abstract String showInformation();

    /** Whether this user may set the given price and discount for a vehicle group. */
    public abstract boolean canEditPricing(VehicleGroup group, double dailyRate, double discountPct);

    /** Login rule: username = first name. */
    public static String defaultUsername(String firstName) {
        return Validator.requireText(firstName, "First name");
    }

    /** Login rule: password = last name. */
    public static String defaultPassword(String lastName) {
        return Validator.requireText(lastName, "Last name");
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public final void setFirstName(String firstName) {
        this.firstName = Validator.requireText(firstName, "First name");
    }

    public String getLastName() { return lastName; }
    public final void setLastName(String lastName) {
        this.lastName = Validator.requireText(lastName, "Last name");
    }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        this.username = Validator.requireText(username, "Username");
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Validator.requireText(passwordHash, "Password");
    }

    public String getEmail() { return email; }
    public final void setEmail(String email) { this.email = Validator.optionalEmail(email); }

    public String getPhone() { return phone; }
    public final void setPhone(String phone) { this.phone = Validator.optionalPhone(phone); }

    @Override
    public String toString() {
        return getFullName() + " (" + getRole().getDisplayName() + ")";
    }
}
