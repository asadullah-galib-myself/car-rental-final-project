package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IChargeable;
import com.carrental.model.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

/** Fleet management for administrators and managers (managers see only their groups). */
public class VehiclesPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User user;
    private final Map<Integer, String> groupNames = new HashMap<>();
    private final JTextField search = new JTextField(12);
    private final JComboBox<Object> typeFilter = UiUtil.filterCombo(VehicleType.values());
    private final JComboBox<Object> statusFilter = UiUtil.filterCombo(VehicleStatus.values());
    private final JTextField maxRate = new JTextField(5);
    private final EntityTable<Vehicle> table = new EntityTable<>(
            new String[]{"ID", "Vehicle", "Type", "Group", "Year", "Rate/day", "Disc %", "Status", "Service due", "Battery"},
            v -> new Object[]{v.getId(), v.getDisplayName(), v.getType(), groupNames.getOrDefault(v.getGroupId(), "?"),
                    v.getYear(), String.format("%.2f", v.getDailyRate()), String.format("%.0f", v.getDiscountPct()),
                    v.getStatus(), v.isMaintenanceDue() ? "YES" : "no",
                    v instanceof IChargeable c ? c.getBatteryLevel() + "%" : "-"});

    public VehiclesPanel(AppContext ctx, User user) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.user = user;
        JButton clear = UiUtil.button("Clear", () -> {
            search.setText("");
            maxRate.setText("");
            typeFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            refresh();
        });
        add(UiUtil.flow(new JLabel("Search:"), search, new JLabel("Type:"), typeFilter, new JLabel("Status:"),
                statusFilter, new JLabel("Max rate:"), maxRate, UiUtil.button("Search", this::refresh), clear),
                BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(UiUtil.flow(
                UiUtil.button("Add vehicle", () -> open(null)),
                UiUtil.button("Edit", () -> open(table.requireSelected())),
                UiUtil.button("Delete", this::delete),
                UiUtil.button("Set price / discount", this::setPrice),
                UiUtil.button("Charge EV", this::charge)), BorderLayout.SOUTH);
    }

    private Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void open(Vehicle existing) {
        new VehicleDialog(window(), ctx, user, existing).setVisible(true);
        refresh();
    }

    private void delete() {
        Vehicle selected = table.requireSelected();
        if (UiUtil.confirm(this, "Delete " + selected.getDisplayName() + "?\n"
                + "(Vehicles with rental history cannot be deleted - set them to RETIRED instead.)")) {
            ctx.vehicles().deleteVehicle(user, selected.getId());
            refresh();
        }
    }

    private void setPrice() {
        Vehicle selected = table.requireSelected();
        JTextField rate = new JTextField(String.valueOf(selected.getDailyRate()));
        JTextField discount = new JTextField(String.valueOf(selected.getDiscountPct()));
        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Daily rate (EUR)", rate);
        UiUtil.addRow(form, 1, "Discount (%)", discount);
        if (JOptionPane.showConfirmDialog(this, form, "Price - " + selected.getDisplayName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            ctx.vehicles().setPricing(user, selected.getId(), UiUtil.parseDouble(rate.getText(), "Daily rate"),
                    UiUtil.parseDouble(discount.getText(), "Discount"));
            refresh();
        }
    }

    private void charge() {
        Vehicle selected = table.requireSelected();
        if (!(selected instanceof IChargeable electric)) {
            throw new ValidationException("Only electric vehicles can be charged.");
        }
        if (electric.getBatteryLevel() >= 100) {
            throw new ValidationException("The battery is already full.");
        }
        new ChargeDialog(window(), ctx, user, selected).setVisible(true);
        refresh();
    }

    @Override
    public void refresh() {
        groupNames.clear();
        ctx.vehicles().getGroups(user).forEach(g -> groupNames.put(g.getId(), g.getName()));
        table.setItems(ctx.vehicles().search(user, search.getText(), UiUtil.selected(typeFilter, VehicleType.class),
                UiUtil.selected(statusFilter, VehicleStatus.class), UiUtil.optionalDouble(maxRate.getText(), "Max rate")));
    }
}
