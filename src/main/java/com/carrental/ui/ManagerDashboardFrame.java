package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;

/** Fleet manager window: own vehicle groups, pricing, maintenance and rental approval. */
public class ManagerDashboardFrame extends BaseDashboardFrame {
    public ManagerDashboardFrame(AppContext ctx, User user) {
        super(ctx, user, "Car Rental System - Fleet Manager");
        addTab("Fleet & pricing", new VehiclesPanel(ctx, user));
        addTab("Rental bookings", new RentalsPanel(ctx, user));
        addTab("Maintenance", new MaintenancePanel(ctx, user));
    }
}
