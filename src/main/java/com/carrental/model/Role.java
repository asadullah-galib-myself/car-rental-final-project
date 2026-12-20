package com.carrental.model;

/** The three access levels of the system. */
public enum Role {
    ADMIN("Administrator"), MANAGER("Fleet Manager"), CUSTOMER("Customer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
