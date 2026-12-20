package com.carrental.model;

/** Fleet manager: works only with the vehicle groups assigned to them. */
public class Manager extends User {
    public Manager(String firstName, String lastName, String email, String phone) {
        super(firstName, lastName, email, phone);
    }

    @Override
    public Role getRole() { return Role.MANAGER; }

    @Override
    public String getRolePermissions() {
        return "Assigned vehicle groups: prices and discounts within limits, maintenance, rental approval.";
    }

    @Override
    public String showInformation() {
        return "MANAGER | " + getFullName() + " | login: " + getUsername() + " | " + getEmail();
    }

    @Override
    public boolean canEditPricing(VehicleGroup group, double dailyRate, double discountPct) {
        return group.getManagerId() != null
                && group.getManagerId() == getId()
                && group.isRateAllowed(dailyRate)
                && group.isDiscountAllowed(discountPct);
    }
}
