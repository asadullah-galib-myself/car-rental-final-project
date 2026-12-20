package com.carrental.model;

/** Customer: can browse vehicles, book them and see their own rentals. */
public class Customer extends User {
    public Customer(String firstName, String lastName, String email, String phone) {
        super(firstName, lastName, email, phone);
    }

    @Override
    public Role getRole() { return Role.CUSTOMER; }

    @Override
    public String getRolePermissions() {
        return "Browse and book vehicles, view own rentals, edit own profile.";
    }

    @Override
    public String showInformation() {
        return "CUSTOMER | " + getFullName() + " | login: " + getUsername()
                + " | " + getEmail() + " | " + getPhone();
    }

    @Override
    public boolean canEditPricing(VehicleGroup group, double dailyRate, double discountPct) {
        return false;
    }
}
