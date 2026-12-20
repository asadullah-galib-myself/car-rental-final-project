package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.exception.ValidationException;
import com.carrental.model.*;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Add/edit vehicle form. Battery fields are active only for electric cars. */
public class VehicleDialog extends JDialog {
    private final AppContext ctx;
    private final User actor;
    private final Vehicle existing;
    private final JComboBox<VehicleType> type = new JComboBox<>(VehicleType.values());
    private final JComboBox<VehicleGroup> group;
    private final JTextField make = new JTextField(16);
    private final JTextField model = new JTextField(16);
    private final JTextField year = new JTextField(String.valueOf(LocalDate.now().getYear()));
    private final JTextField plate = new JTextField(16);
    private final JTextField rate = new JTextField("50");
    private final JTextField discount = new JTextField("0");
    private final JComboBox<VehicleStatus> status = new JComboBox<>(VehicleStatus.values());
    private final JTextField batteryKwh = new JTextField("60");
    private final JTextField batteryLevel = new JTextField("80");

    public VehicleDialog(Window owner, AppContext ctx, User actor, Vehicle existing) {
        super(owner, existing == null ? "Add vehicle" : "Edit vehicle", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.actor = actor;
        this.existing = existing;
        group = new JComboBox<>(ctx.vehicles().getGroups(actor).toArray(new VehicleGroup[0]));

        if (existing != null) {
            type.setSelectedItem(existing.getType());
            type.setEnabled(false);
            for (int i = 0; i < group.getItemCount(); i++) {
                if (group.getItemAt(i).getId() == existing.getGroupId()) {
                    group.setSelectedIndex(i);
                }
            }
            make.setText(existing.getMake());
            model.setText(existing.getModel());
            year.setText(String.valueOf(existing.getYear()));
            plate.setText(existing.getLicensePlate());
            rate.setText(String.valueOf(existing.getDailyRate()));
            discount.setText(String.valueOf(existing.getDiscountPct()));
            status.setSelectedItem(existing.getStatus());
            if (existing instanceof ElectricCar ev) {
                batteryKwh.setText(String.valueOf(ev.getBatteryCapacityKwh()));
                batteryLevel.setText(String.valueOf(ev.getBatteryLevel()));
            }
        }
        type.addActionListener(e -> syncBattery());

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Type", type);
        UiUtil.addRow(form, 1, "Vehicle group *", group);
        UiUtil.addRow(form, 2, "Make *", make);
        UiUtil.addRow(form, 3, "Model *", model);
        UiUtil.addRow(form, 4, "Year *", year);
        UiUtil.addRow(form, 5, "License plate *", plate);
        UiUtil.addRow(form, 6, "Daily rate (EUR) *", rate);
        UiUtil.addRow(form, 7, "Discount (%)", discount);
        UiUtil.addRow(form, 8, "Status", status);
        UiUtil.addRow(form, 9, "Battery capacity (kWh)", batteryKwh);
        UiUtil.addRow(form, 10, "Battery level (%)", batteryLevel);
        syncBattery();

        JButton save = UiUtil.button("Save", this::save);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 16, 10, 16));
        content.add(form, BorderLayout.CENTER);
        content.add(UiUtil.flow(save, cancel), BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    private void syncBattery() {
        boolean electric = type.getSelectedItem() == VehicleType.ELECTRIC;
        batteryKwh.setEnabled(electric);
        batteryLevel.setEnabled(electric);
    }

    private void save() {
        VehicleGroup selectedGroup = (VehicleGroup) group.getSelectedItem();
        if (selectedGroup == null) {
            throw new ValidationException("Choose a vehicle group.");
        }
        int yearValue = UiUtil.parseInt(year.getText(), "Year");
        double rateValue = UiUtil.parseDouble(rate.getText(), "Daily rate");
        double discountValue = UiUtil.parseDouble(discount.getText(), "Discount");
        boolean electric = type.getSelectedItem() == VehicleType.ELECTRIC;
        double kwh = electric ? UiUtil.parseDouble(batteryKwh.getText(), "Battery capacity") : 0;
        int level = electric ? UiUtil.parseInt(batteryLevel.getText(), "Battery level") : 0;

        if (existing == null) {
            int g = selectedGroup.getId();
            String mk = make.getText();
            String md = model.getText();
            String pl = plate.getText();
            Vehicle vehicle = switch ((VehicleType) type.getSelectedItem()) {
                case ECONOMY -> new EconomyCar(g, mk, md, yearValue, pl, rateValue, discountValue);
                case LUXURY -> new LuxuryCar(g, mk, md, yearValue, pl, rateValue, discountValue);
                case SUV -> new SUV(g, mk, md, yearValue, pl, rateValue, discountValue);
                case ELECTRIC -> new ElectricCar(g, mk, md, yearValue, pl, rateValue, discountValue, kwh, level);
            };
            vehicle.setStatus((VehicleStatus) status.getSelectedItem());
            ctx.vehicles().addVehicle(actor, vehicle);
        } else {
            existing.setGroupId(selectedGroup.getId());
            existing.setMake(make.getText());
            existing.setModel(model.getText());
            existing.setYear(yearValue);
            existing.setLicensePlate(plate.getText());
            existing.setDailyRate(rateValue);
            existing.setDiscountPct(discountValue);
            existing.setStatus((VehicleStatus) status.getSelectedItem());
            if (existing instanceof ElectricCar ev) {
                ev.setBatteryCapacityKwh(kwh);
                ev.setBatteryLevel(level);
            }
            ctx.vehicles().updateVehicle(actor, existing);
        }
        UiUtil.showInfo(this, "Vehicle saved.");
        dispose();
    }
}
