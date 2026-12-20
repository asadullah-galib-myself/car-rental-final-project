package com.carrental.model;

/** Premium car: 20% luxury surcharge covering premium insurance. */
public class LuxuryCar extends Vehicle {
    public LuxuryCar(int groupId, String make, String model, int year,
              String licensePlate, double dailyRate, double discountPct) {
        super(groupId, make, model, year, licensePlate, dailyRate, discountPct);
    }

    @Override
    public VehicleType getType() { return VehicleType.LUXURY; }

    @Override
    public int getServiceIntervalDays() { return 120; }

    @Override
    public double calculateRentalPrice(int days) {
        return round2(discountedBase(days) * 1.20);
    }
}
