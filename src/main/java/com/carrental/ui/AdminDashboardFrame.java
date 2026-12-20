package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;

/** Administrator window: users, vehicles, rentals and maintenance. */
public class AdminDashboardFrame extends BaseDashboardFrame {
    public AdminDashboardFrame(AppContext ctx, User user) {
        super(ctx, user, "Car Rental System - Administrator");
        addTab("Users", new UsersPanel(ctx, user));
        addTab("Vehicles", new VehiclesPanel(ctx, user));
        addTab("Rentals", new RentalsPanel(ctx, user));
        addTab("Maintenance", new MaintenancePanel(ctx, user));
    }
}
