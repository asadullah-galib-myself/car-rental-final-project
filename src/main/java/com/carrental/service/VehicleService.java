package com.carrental.service;

import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IChargeable;
import com.carrental.interfaces.IVehicleGroupRepository;
import com.carrental.interfaces.IVehicleRepository;
import com.carrental.model.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Fleet, pricing and charging use cases. */
public class VehicleService {
    private final IVehicleRepository vehicles;
    private final IVehicleGroupRepository groups;
    private final AccessPolicy policy;

    public VehicleService(IVehicleRepository vehicles, IVehicleGroupRepository groups, AccessPolicy policy) {
        this.vehicles = vehicles;
        this.groups = groups;
        this.policy = policy;
    }

    /** Staff view: admins see everything, managers only their groups. */
    public List<Vehicle> search(User actor, String text, VehicleType type, VehicleStatus status, Double maxRate) {
        policy.requireStaff(actor);
        Set<Integer> allowed = policy.managedGroupIds(actor);
        return vehicles.search(text, type, status, maxRate).stream()
                .filter(v -> allowed.contains(v.getGroupId())).toList();
    }

    /** Customer view: vehicles free for the whole period. */
    public List<Vehicle> browseAvailable(LocalDate start, LocalDate end, String text,
                                         VehicleType type, Double maxRate) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new ValidationException("Choose a start date and a later end date.");
        }
        String q = text == null ? "" : text.trim().toLowerCase();
        return vehicles.findAvailable(start, end).stream()
                .filter(v -> q.isEmpty() || (v.getDisplayName() + " " + v.getYear()).toLowerCase().contains(q))
                .filter(v -> type == null || v.getType() == type)
                .filter(v -> maxRate == null || v.getDailyRate() * (1 - v.getDiscountPct() / 100.0) <= maxRate)
                .toList();
    }

    public Vehicle findById(int id) {
        return vehicles.findById(id).orElseThrow(() -> new ValidationException("Vehicle not found."));
    }

    public Vehicle addVehicle(User actor, Vehicle vehicle) {
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        checkPricing(actor, vehicle);
        if (vehicles.plateExists(vehicle.getLicensePlate(), 0)) {
            throw new ValidationException("A vehicle with this license plate already exists.");
        }
        return vehicles.add(vehicle);
    }

    public void updateVehicle(User actor, Vehicle vehicle) {
        policy.requireGroupAccess(actor, findById(vehicle.getId()).getGroupId());
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        checkPricing(actor, vehicle);
        if (vehicles.plateExists(vehicle.getLicensePlate(), vehicle.getId())) {
            throw new ValidationException("A vehicle with this license plate already exists.");
        }
        vehicles.update(vehicle);
    }

    public void deleteVehicle(User actor, int vehicleId) {
        policy.requireGroupAccess(actor, findById(vehicleId).getGroupId());
        vehicles.delete(vehicleId);
    }

    /** Manager use case: adjust price and discount within the group's limits. */
    public void setPricing(User actor, int vehicleId, double dailyRate, double discountPct) {
        Vehicle vehicle = findById(vehicleId);
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        vehicle.setDailyRate(dailyRate);
        vehicle.setDiscountPct(discountPct);
        checkPricing(actor, vehicle);
        vehicles.update(vehicle);
    }

    public void setStatus(User actor, int vehicleId, VehicleStatus status) {
        Vehicle vehicle = findById(vehicleId);
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        vehicle.setStatus(status);
        vehicles.update(vehicle);
    }

    private void checkPricing(User actor, Vehicle vehicle) {
        VehicleGroup group = groups.findById(vehicle.getGroupId())
                .orElseThrow(() -> new ValidationException("Vehicle group not found."));
        if (!actor.canEditPricing(group, vehicle.getDailyRate(), vehicle.getDiscountPct())) {
            throw new ValidationException(String.format(
                    "For group '%s' the daily rate must be %.2f-%.2f EUR and the discount at most %.0f%%.",
                    group.getName(), group.getMinDailyRate(), group.getMaxDailyRate(), group.getMaxDiscountPct()));
        }
    }

    // ---- electric vehicles ----

    public double chargingCost(int vehicleId, int targetLevel) {
        return asChargeable(findById(vehicleId)).calculateChargingCost(targetLevel);
    }

    /** Charges the battery and saves it; returns the charging cost. */
    public double chargeVehicle(User actor, int vehicleId, int targetLevel) {
        Vehicle vehicle = findById(vehicleId);
        policy.requireGroupAccess(actor, vehicle.getGroupId());
        IChargeable electric = asChargeable(vehicle);
        double cost = electric.calculateChargingCost(targetLevel);
        electric.chargeVehicle(targetLevel);
        vehicles.update(vehicle);
        return cost;
    }

    private IChargeable asChargeable(Vehicle vehicle) {
        if (vehicle instanceof IChargeable electric) {
            return electric;
        }
        throw new ValidationException(vehicle.getDisplayName() + " is not an electric vehicle.");
    }

    // ---- vehicle groups ----

    public List<VehicleGroup> getGroups(User actor) {
        policy.requireStaff(actor);
        return groups.findAll().stream().filter(g -> policy.managedGroupIds(actor).contains(g.getId())).toList();
    }

    public VehicleGroup addGroup(User actor, VehicleGroup group) {
        policy.requireAdmin(actor);
        return groups.add(group);
    }

    public void updateGroup(User actor, VehicleGroup group) {
        policy.requireAdmin(actor);
        groups.update(group);
    }

    public void deleteGroup(User actor, int groupId) {
        policy.requireAdmin(actor);
        groups.delete(groupId);
    }
}
