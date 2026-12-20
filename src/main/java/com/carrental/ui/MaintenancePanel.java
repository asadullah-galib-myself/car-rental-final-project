package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

/** Maintenance records plus the list of vehicles whose service is due. */
public class MaintenancePanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User user;
    private final Map<Integer, String> vehicleNames = new HashMap<>();
    private final EntityTable<MaintenanceLog> logs = new EntityTable<>(
            new String[]{"ID", "Vehicle", "Date", "Description", "Cost (EUR)", "Status"},
            l -> new Object[]{l.getId(), vehicleNames.computeIfAbsent(l.getVehicleId(), this::nameOf), l.getServiceDate(),
                    l.getDescription(), String.format("%.2f", l.getCost()), l.getStatus()});
    private final EntityTable<Vehicle> due = new EntityTable<>(
            new String[]{"Vehicle", "Type", "Last service", "Interval (days)", "Total maintenance cost"},
            v -> new Object[]{v.getDisplayName(), v.getType(),
                    v.getLastServiceDate() == null ? "never" : v.getLastServiceDate(), v.getServiceIntervalDays(),
                    String.format("%.2f", v.getMaintenanceCost())});

    public MaintenancePanel(AppContext ctx, User user) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.user = user;
        JPanel dueBox = new JPanel(new BorderLayout());
        dueBox.setBorder(BorderFactory.createTitledBorder("Vehicles with service due"));
        dueBox.add(due, BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, logs, dueBox);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
        add(UiUtil.flow(
                UiUtil.button("Schedule maintenance", this::schedule),
                UiUtil.button("Mark completed", this::complete),
                UiUtil.button("Cancel", this::cancel),
                UiUtil.button("Delete", this::delete)), BorderLayout.SOUTH);
    }

    private String nameOf(int vehicleId) {
        try {
            return ctx.vehicles().findById(vehicleId).getDisplayName();
        } catch (RuntimeException e) {
            return "#" + vehicleId;
        }
    }

    private void schedule() {
        Vehicle preselected = due.requireSelectedOrNull();
        new MaintenanceDialog(SwingUtilities.getWindowAncestor(this), ctx, user,
                ctx.vehicles().search(user, null, null, null, null), preselected).setVisible(true);
        refresh();
    }

    private void complete() {
        MaintenanceLog log = logs.requireSelected();
        String input = JOptionPane.showInputDialog(this, "Actual cost (EUR):", String.valueOf(log.getCost()));
        if (input != null) {
            ctx.maintenance().complete(user, log.getId(), UiUtil.parseDouble(input, "Cost"));
            refresh();
        }
    }

    private void cancel() {
        MaintenanceLog log = logs.requireSelected();
        if (UiUtil.confirm(this, "Cancel this scheduled maintenance?")) {
            ctx.maintenance().cancel(user, log.getId());
            refresh();
        }
    }

    private void delete() {
        MaintenanceLog log = logs.requireSelected();
        if (UiUtil.confirm(this, "Delete maintenance record #" + log.getId() + "?")) {
            ctx.maintenance().delete(user, log.getId());
            refresh();
        }
    }

    @Override
    public void refresh() {
        vehicleNames.clear();
        logs.setItems(ctx.maintenance().findVisible(user));
        due.setItems(ctx.maintenance().findDueVehicles(user));
    }
}
