package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.exception.ValidationException;
import com.carrental.model.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

/** Rental orders. Customers see their own and can cancel; staff approve and process; admins also create/delete. */
public class RentalsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User user;
    private final Map<Integer, String> userNames = new HashMap<>();
    private final Map<Integer, String> vehicleNames = new HashMap<>();
    private final JComboBox<Object> statusFilter = UiUtil.filterCombo(RentalStatus.values());
    private final EntityTable<Rental> table = new EntityTable<>(
            new String[]{"ID", "Customer", "Vehicle", "Start", "Return", "Days", "Total (EUR)", "Status"},
            r -> new Object[]{r.getId(), userName(r.getCustomerId()), vehicleName(r.getVehicleId()), r.getStartDate(),
                    r.getEndDate(), r.getDays(), String.format("%.2f", r.getTotalPrice()), r.getStatus()});

    public RentalsPanel(AppContext ctx, User user) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.user = user;
        add(UiUtil.flow(new JLabel("Status:"), statusFilter, UiUtil.button("Filter", this::refresh)),
                BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);

        JPanel buttons = UiUtil.flow();
        if (user.getRole() == Role.CUSTOMER) {
            buttons.add(UiUtil.button("Cancel booking", () -> cancel("Cancel this booking?")));
        } else {
            buttons.add(UiUtil.button("Approve", () -> act(id -> ctx.rentals().approve(user, id))));
            buttons.add(UiUtil.button("Reject / cancel", () -> cancel("Reject or cancel this rental?")));
            buttons.add(UiUtil.button("Hand over (start)", () -> act(id -> ctx.rentals().startRental(user, id))));
            buttons.add(UiUtil.button("Return (complete)", () -> act(id -> ctx.rentals().completeRental(user, id))));
        }
        if (user.getRole() == Role.ADMIN) {
            buttons.add(UiUtil.button("New booking", this::newBooking));
            buttons.add(UiUtil.button("Delete", this::delete));
        }
        add(buttons, BorderLayout.SOUTH);
    }

    private String userName(int id) {
        return userNames.computeIfAbsent(id, i -> {
            try {
                return ctx.users().findById(i).getFullName();
            } catch (RuntimeException e) {
                return "#" + i;
            }
        });
    }

    private String vehicleName(int id) {
        return vehicleNames.computeIfAbsent(id, i -> {
            try {
                return ctx.vehicles().findById(i).getDisplayName();
            } catch (RuntimeException e) {
                return "#" + i;
            }
        });
    }

    private void act(java.util.function.IntConsumer action) {
        action.accept(table.requireSelected().getId());
        refresh();
    }

    private void cancel(String question) {
        Rental selected = table.requireSelected();
        if (UiUtil.confirm(this, question)) {
            ctx.rentals().cancel(user, selected.getId());
            refresh();
        }
    }

    private void delete() {
        Rental selected = table.requireSelected();
        if (UiUtil.confirm(this, "Permanently delete rental #" + selected.getId() + "?")) {
            ctx.rentals().deleteRental(user, selected.getId());
            refresh();
        }
    }

    private void newBooking() {
        List<Vehicle> vehicles = ctx.vehicles().search(user, null, null, VehicleStatus.AVAILABLE, null);
        List<User> customers = ctx.users().search(user, null, Role.CUSTOMER);
        if (vehicles.isEmpty() || customers.isEmpty()) {
            throw new ValidationException("There must be at least one available vehicle and one customer.");
        }
        new BookingDialog(SwingUtilities.getWindowAncestor(this), ctx, user, vehicles, null, customers)
                .setVisible(true);
        refresh();
    }

    @Override
    public void refresh() {
        userNames.clear();
        vehicleNames.clear();
        table.setItems(ctx.rentals().findVisible(user, UiUtil.selected(statusFilter, RentalStatus.class)));
    }
}
