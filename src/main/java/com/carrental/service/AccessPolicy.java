package com.carrental.service;

import com.carrental.exception.AuthenticationException;
import com.carrental.interfaces.IVehicleGroupRepository;
import com.carrental.interfaces.IVehicleRepository;
import com.carrental.model.Role;
import com.carrental.model.User;
import com.carrental.model.Vehicle;
import com.carrental.model.VehicleGroup;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Single place for role and ownership checks (Single Responsibility). */
public class AccessPolicy {
    private final IVehicleGroupRepository groups;
    private final IVehicleRepository vehicles;

    public AccessPolicy(IVehicleGroupRepository groups, IVehicleRepository vehicles) {
        this.groups = groups;
        this.vehicles = vehicles;
    }

    public void requireAdmin(User actor) {
        if (actor.getRole() != Role.ADMIN) {
            throw new AuthenticationException("Only an administrator can do this.");
        }
    }

    public void requireStaff(User actor) {
        if (actor.getRole() == Role.CUSTOMER) {
            throw new AuthenticationException("You do not have permission to do this.");
        }
    }

    /** Admins reach every group; managers only the groups assigned to them. */
    public void requireGroupAccess(User actor, int groupId) {
        requireStaff(actor);
        if (actor.getRole() == Role.MANAGER && !managedGroupIds(actor).contains(groupId)) {
            throw new AuthenticationException("This vehicle group is not assigned to you.");
        }
    }

    public Set<Integer> managedGroupIds(User actor) {
        List<VehicleGroup> list = switch (actor.getRole()) {
            case ADMIN -> groups.findAll();
            case MANAGER -> groups.findByManager(actor.getId());
            case CUSTOMER -> List.of();
        };
        return list.stream().map(VehicleGroup::getId).collect(Collectors.toSet());
    }

    public Set<Integer> visibleVehicleIds(User actor) {
        Set<Integer> groupIds = managedGroupIds(actor);
        return vehicles.findAll().stream().filter(v -> groupIds.contains(v.getGroupId()))
                .map(Vehicle::getId).collect(Collectors.toSet());
    }
}
