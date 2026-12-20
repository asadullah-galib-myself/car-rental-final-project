package com.carrental.interfaces;

/** Capability of vehicles with a rechargeable battery. */
public interface IChargeable {
    int getBatteryLevel();

    double getBatteryCapacityKwh();

    /** Cost of charging from the current level up to targetLevel (percent). */
    double calculateChargingCost(int targetLevel);

    /** Charges the battery up to targetLevel (percent). */
    void chargeVehicle(int targetLevel);
}
