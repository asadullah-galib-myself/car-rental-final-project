package com.carrental.interfaces;

import com.carrental.model.VehicleGroup;
import java.util.List;

public interface IVehicleGroupRepository extends IRepository<VehicleGroup> {
    List<VehicleGroup> findByManager(int managerId);
}
