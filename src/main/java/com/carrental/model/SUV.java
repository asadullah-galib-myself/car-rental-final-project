package com.carrental.model;

/** SUV: 10% mileage factor plus 12 EUR per day full insurance. */
public class SUV extends Vehicle {
    public SUV(int groupId, String make, String model, int year,
              String licensePlate, double dailyRate, double discountPct) {
        super(groupId, make, model, year, licensePlate, dailyRate, discountPct);
    }

    @Override
    public VehicleType getType() { return VehicleType.SUV; }

    @Override
    public int getServiceIntervalDays() { return 150; }

    @Override
    public double calculateRentalPrice(int days) {
        return round2(discountedBase(days) * 1.10 + 12.0 * days);
    }
}
