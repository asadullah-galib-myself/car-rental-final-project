package com.carrental.model;

import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IChargeable;
import com.carrental.util.Validator;

/** Electric car: 5% eco discount, flat charging fee, and a rechargeable battery. */
public class ElectricCar extends Vehicle implements IChargeable {
    public static final double PRICE_PER_KWH = 0.25;
    private static final double CHARGING_FEE = 10.0;

    private double batteryCapacityKwh;
    private int batteryLevel;

    public ElectricCar(int groupId, String make, String model, int year, String licensePlate,
                       double dailyRate, double discountPct, double batteryCapacityKwh, int batteryLevel) {
        super(groupId, make, model, year, licensePlate, dailyRate, discountPct);
        setBatteryCapacityKwh(batteryCapacityKwh);
        setBatteryLevel(batteryLevel);
    }

    @Override
    public VehicleType getType() { return VehicleType.ELECTRIC; }

    @Override
    public int getServiceIntervalDays() { return 365; }

    @Override
    public double calculateRentalPrice(int days) {
        return round2(discountedBase(days) * 0.95 + CHARGING_FEE);
    }

    @Override
    public double calculateChargingCost(int targetLevel) {
        checkTarget(targetLevel);
        return round2(batteryCapacityKwh * (targetLevel - batteryLevel) / 100.0 * PRICE_PER_KWH);
    }

    @Override
    public void chargeVehicle(int targetLevel) {
        checkTarget(targetLevel);
        this.batteryLevel = targetLevel;
    }

    private void checkTarget(int targetLevel) {
        if (targetLevel <= batteryLevel || targetLevel > 100) {
            throw new ValidationException("Target level must be above " + batteryLevel + "% and at most 100%.");
        }
    }

    @Override
    public String showInformation() {
        return super.showInformation() + String.format(" | battery %d%% of %.0f kWh", batteryLevel, batteryCapacityKwh);
    }

    @Override
    public int getBatteryLevel() { return batteryLevel; }
    public final void setBatteryLevel(int level) {
        this.batteryLevel = (int) Validator.requireRange(level, 0, 100, "Battery level");
    }

    @Override
    public double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public final void setBatteryCapacityKwh(double kwh) {
        this.batteryCapacityKwh = Validator.requirePositive(kwh, "Battery capacity");
    }
}
