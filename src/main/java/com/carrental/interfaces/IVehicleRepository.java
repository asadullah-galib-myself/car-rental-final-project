package com.carrental.interfaces;

import com.carrental.model.Vehicle;
import com.carrental.model.VehicleStatus;
import com.carrental.model.VehicleType;
import java.time.LocalDate;
import java.util.List;

public interface IVehicleRepository extends IRepository<Vehicle> {
    /** Any argument may be null, meaning "no filter". */
    List<Vehicle> search(String text, VehicleType type, VehicleStatus status, Double maxDailyRate);

    List<Vehicle> findByGroup(int groupId);

    /** Vehicles with status AVAILABLE and no active booking overlapping the period. */
    List<Vehicle> findAvailable(LocalDate start, LocalDate end);

    boolean plateExists(String licensePlate, int excludeVehicleId);
}
