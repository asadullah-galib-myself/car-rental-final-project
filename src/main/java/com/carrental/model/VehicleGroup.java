package com.carrental.model;

import com.carrental.exception.ValidationException;
import com.carrental.util.Validator;

/** A group of vehicles with the price limits its manager must respect. */
public class VehicleGroup {
    private int id;
    private String name;
    private Integer managerId;
    private double minDailyRate;
    private double maxDailyRate;
    private double maxDiscountPct;

    public VehicleGroup(String name, Integer managerId, double minDailyRate,
                        double maxDailyRate, double maxDiscountPct) {
        setName(name);
        setManagerId(managerId);
        setRateRange(minDailyRate, maxDailyRate);
        setMaxDiscountPct(maxDiscountPct);
    }

    public boolean isRateAllowed(double rate) {
        return rate >= minDailyRate && rate <= maxDailyRate;
    }

    public boolean isDiscountAllowed(double discountPct) {
        return discountPct >= 0 && discountPct <= maxDiscountPct;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public final void setName(String name) { this.name = Validator.requireText(name, "Group name"); }

    public Integer getManagerId() { return managerId; }
    public final void setManagerId(Integer managerId) { this.managerId = managerId; }

    public double getMinDailyRate() { return minDailyRate; }
    public double getMaxDailyRate() { return maxDailyRate; }

    public final void setRateRange(double min, double max) {
        Validator.requirePositive(min, "Minimum daily rate");
        if (max < min) {
            throw new ValidationException("Maximum rate must not be lower than the minimum rate.");
        }
        this.minDailyRate = min;
        this.maxDailyRate = max;
    }

    public double getMaxDiscountPct() { return maxDiscountPct; }
    public final void setMaxDiscountPct(double pct) {
        this.maxDiscountPct = Validator.requireRange(pct, 0, 50, "Maximum discount");
    }

    @Override
    public String toString() { return name; }
}
