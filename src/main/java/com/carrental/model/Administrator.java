package com.carrental.model;

/** Full access to all system data. */
public class Administrator extends User {
    public Administrator(String firstName, String lastName, String email, String phone) {
        super(firstName, lastName, email, phone);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    public String getRolePermissions() {
        return "Full access: users, vehicles, prices, maintenance and all rental orders.";
    }

    @Override
    public String showInformation() {
        return "ADMIN | " + getFullName() + " | login: " + getUsername() + " | " + getRolePermissions();
    }

    @Override
    public boolean canEditPricing(VehicleGroup group, double dailyRate, double discountPct) {
        return dailyRate > 0 && discountPct >= 0 && discountPct <= 50;
    }
}
