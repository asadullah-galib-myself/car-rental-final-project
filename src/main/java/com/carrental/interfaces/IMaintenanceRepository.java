package com.carrental.interfaces;

import com.carrental.model.MaintenanceLog;
import com.carrental.model.MaintenanceStatus;
import java.util.List;

public interface IMaintenanceRepository extends IRepository<MaintenanceLog> {
    List<MaintenanceLog> findByVehicle(int vehicleId);

    List<MaintenanceLog> findByStatus(MaintenanceStatus status);
}
