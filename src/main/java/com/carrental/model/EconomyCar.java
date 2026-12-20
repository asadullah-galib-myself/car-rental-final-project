package com.carrental.model;

/** Budget car: 10% weekly discount for rentals of 7 days or more. */
public class EconomyCar extends Vehicle {
    public EconomyCar(int groupId, String make, String model, int year,
              String licensePlate, double dailyRate, double discountPct) {
        super(groupId, make, model, year, licensePlate, dailyRate, discountPct);
    }

    @Override
    public VehicleType getType() { return VehicleType.ECONOMY; }

    @Override
    public int getServiceIntervalDays() { return 180; }

    @Override
    public double calculateRentalPrice(int days) {
        double price = discountedBase(days);
        return round2(days >= 7 ? price * 0.90 : price);
    }
}
