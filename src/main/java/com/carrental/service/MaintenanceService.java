package com.carrental.service;

import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IMaintenanceRepository;
import com.carrental.interfaces.IVehicleRepository;
import com.carrental.model.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Maintenance scheduling, completion and due-service tracking (IMaintainable). */
public class MaintenanceService {
    private final IMaintenanceRepository logs;
    private final IVehicleRepository vehicles;
    private final AccessPolicy policy;

    public MaintenanceService(IMaintenanceRepository logs, IVehicleRepository vehicles, AccessPolicy policy) {
        this.logs = logs;
        this.vehicles = vehicles;
        this.policy = policy;
    }

    public MaintenanceLog schedule(User actor, int vehicleId, LocalDate date, String description, double cost) {
        Vehicle vehicle = loadVehicle(vehicleId);
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        return logs.add(vehicle.scheduleMaintenance(date, description, cost));
    }

    /** Marks the work as done with its real cost; a vehicle in maintenance becomes available again. */
    public void complete(User actor, int logId, double actualCost) {
        MaintenanceLog log = requireScheduled(actor, logId);
        log.setCost(actualCost);
        log.setStatus(MaintenanceStatus.COMPLETED);
        logs.update(log);
        Vehicle vehicle = loadVehicle(log.getVehicleId());
        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicles.update(vehicle);
        }
    }

    public void cancel(User actor, int logId) {
        MaintenanceLog log = requireScheduled(actor, logId);
        log.setStatus(MaintenanceStatus.CANCELLED);
        logs.update(log);
    }

    public void delete(User actor, int logId) {
        policy.requireGroupAccess(actor, loadVehicle(load(logId).getVehicleId()).getGroupId());
        logs.delete(logId);
    }

    public List<MaintenanceLog> findVisible(User actor) {
        policy.requireStaff(actor);
        Set<Integer> ids = policy.visibleVehicleIds(actor);
        return logs.findAll().stream().filter(l -> ids.contains(l.getVehicleId())).toList();
    }

    public List<MaintenanceLog> findByVehicle(User actor, int vehicleId) {
        policy.requireGroupAccess(actor, loadVehicle(vehicleId).getGroupId());
        return logs.findByVehicle(vehicleId);
    }

    /** Vehicles in the user's scope whose service interval has passed. */
    public List<Vehicle> findDueVehicles(User actor) {
        policy.requireStaff(actor);
        Set<Integer> ids = policy.visibleVehicleIds(actor);
        return vehicles.findAll().stream()
                .filter(v -> ids.contains(v.getId()))
                .filter(v -> v.getStatus() != VehicleStatus.RETIRED && v.isMaintenanceDue()).toList();
    }

    private MaintenanceLog requireScheduled(User actor, int logId) {
        MaintenanceLog log = load(logId);
        policy.requireGroupAccess(actor, loadVehicle(log.getVehicleId()).getGroupId());
        if (log.getStatus() != MaintenanceStatus.SCHEDULED) {
            throw new ValidationException("Only scheduled maintenance can be changed.");
        }
        return log;
    }

    private MaintenanceLog load(int id) {
        return logs.findById(id).orElseThrow(() -> new ValidationException("Maintenance record not found."));
    }

    private Vehicle loadVehicle(int id) {
        return vehicles.findById(id).orElseThrow(() -> new ValidationException("Vehicle not found."));
    }
}
