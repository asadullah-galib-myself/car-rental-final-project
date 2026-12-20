package com.carrental.model;

import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IMaintainable;
import com.carrental.util.Validator;
import java.time.LocalDate;

/** Base class of all vehicles; subclasses define their own price and service rules. */
public abstract class Vehicle implements IMaintainable {
    private int id;
    private int groupId;
    private String make;
    private String model;
    private int year;
    private String licensePlate;
    private double dailyRate;
    private double discountPct;
    private VehicleStatus status = VehicleStatus.AVAILABLE;
    private LocalDate lastServiceDate;
    private double maintenanceCost;

    protected Vehicle(int groupId, String make, String model, int year,
                      String licensePlate, double dailyRate, double discountPct) {
        this.groupId = groupId;
        setMake(make);
        setModel(model);
        setYear(year);
        setLicensePlate(licensePlate);
        setDailyRate(dailyRate);
        setDiscountPct(discountPct);
    }

    public abstract VehicleType getType();

    /** Final price for the given number of days, including type specific rules. */
    public abstract double calculateRentalPrice(int days);

    /** Days between two services for this kind of vehicle. */
    public abstract int getServiceIntervalDays();

    /** Daily rate times days with the manager's discount applied. */
    protected final double discountedBase(int days) {
        if (days <= 0) {
            throw new ValidationException("A rental must last at least one day.");
        }
        return dailyRate * days * (1 - discountPct / 100.0);
    }

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public String getDisplayName() {
        return make + " " + model + " (" + licensePlate + ")";
    }

    public String showInformation() {
        return String.format("%s | %s %s %d | %s | %.2f EUR/day (-%.0f%%) | %s",
                getType(), make, model, year, licensePlate, dailyRate, discountPct, status);
    }

    @Override
    public boolean isMaintenanceDue() {
        return lastServiceDate == null
                || !lastServiceDate.plusDays(getServiceIntervalDays()).isAfter(LocalDate.now());
    }

    @Override
    public MaintenanceLog scheduleMaintenance(LocalDate date, String description, double estimatedCost) {
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new ValidationException("Maintenance cannot be scheduled in the past.");
        }
        Validator.requireRange(estimatedCost, 0, 1_000_000, "Maintenance cost");
        return new MaintenanceLog(id, date, description, estimatedCost, MaintenanceStatus.SCHEDULED);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public String getMake() { return make; }
    public final void setMake(String make) { this.make = Validator.requireText(make, "Make"); }

    public String getModel() { return model; }
    public final void setModel(String model) { this.model = Validator.requireText(model, "Model"); }

    public int getYear() { return year; }
    public final void setYear(int year) {
        this.year = (int) Validator.requireRange(year, 1990, LocalDate.now().getYear() + 1, "Year");
    }

    public String getLicensePlate() { return licensePlate; }
    public final void setLicensePlate(String plate) {
        String value = Validator.requireText(plate, "License plate").toUpperCase();
        if (!value.matches("[A-Z0-9 \\-]{3,10}")) {
            throw new ValidationException("License plate must have 3-10 letters or digits.");
        }
        this.licensePlate = value;
    }

    public double getDailyRate() { return dailyRate; }
    public final void setDailyRate(double rate) {
        this.dailyRate = Validator.requirePositive(rate, "Daily rate");
    }

    public double getDiscountPct() { return discountPct; }
    public final void setDiscountPct(double pct) {
        this.discountPct = Validator.requireRange(pct, 0, 50, "Discount");
    }

    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) {
        this.status = java.util.Objects.requireNonNull(status, "status");
    }

    @Override
    public LocalDate getLastServiceDate() { return lastServiceDate; }
    public void setLastServiceDate(LocalDate date) { this.lastServiceDate = date; }

    @Override
    public double getMaintenanceCost() { return maintenanceCost; }
    public void setMaintenanceCost(double cost) { this.maintenanceCost = cost; }

    @Override
    public String toString() { return getDisplayName(); }
}
