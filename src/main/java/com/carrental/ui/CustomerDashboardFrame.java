package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;

/** Customer window: browse and book vehicles, own rentals and profile. */
public class CustomerDashboardFrame extends BaseDashboardFrame {
    public CustomerDashboardFrame(AppContext ctx, User user) {
        super(ctx, user, "Car Rental System - Customer");
        addTab("Browse & book", new BrowsePanel(ctx, user));
        addTab("My rentals", new RentalsPanel(ctx, user));
        addTab("My profile", new ProfilePanel(ctx, user));
    }
}
