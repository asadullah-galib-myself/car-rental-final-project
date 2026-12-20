package com.carrental;

import com.carrental.interfaces.*;
import com.carrental.repository.*;
import com.carrental.service.*;

/**
 * Composition root: the only class that knows the concrete JDBC repositories.
 * Everything else depends on interfaces (Dependency Inversion).
 */
public final class AppContext {
    private final AuthService authService;
    private final UserService userService;
    private final VehicleService vehicleService;
    private final RentalService rentalService;
    private final MaintenanceService maintenanceService;

    public AppContext() {
        IUserRepository users = new UserRepository();
        IVehicleGroupRepository groups = new VehicleGroupRepository();
        IVehicleRepository vehicles = new VehicleRepository();
        IRentalRepository rentals = new RentalRepository();
        IMaintenanceRepository logs = new MaintenanceRepository();
        AccessPolicy policy = new AccessPolicy(groups, vehicles);

        authService = new AuthService(users);
        userService = new UserService(users, policy);
        vehicleService = new VehicleService(vehicles, groups, policy);
        rentalService = new RentalService(rentals, vehicles, policy);
        maintenanceService = new MaintenanceService(logs, vehicles, policy);
    }

    public AuthService auth() { return authService; }
    public UserService users() { return userService; }
    public VehicleService vehicles() { return vehicleService; }
    public RentalService rentals() { return rentalService; }
    public MaintenanceService maintenance() { return maintenanceService; }
}
