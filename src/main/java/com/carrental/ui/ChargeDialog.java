package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.interfaces.IChargeable;
import com.carrental.model.User;
import com.carrental.model.Vehicle;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Charge an electric vehicle (IChargeable) with a live cost preview. */
public class ChargeDialog extends JDialog {
    private final AppContext ctx;
    private final User actor;
    private final Vehicle vehicle;
    private final JSpinner target;
    private final JLabel cost = new JLabel();

    public ChargeDialog(Window owner, AppContext ctx, User actor, Vehicle vehicle) {
        super(owner, "Charge " + vehicle.getDisplayName(), ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.actor = actor;
        this.vehicle = vehicle;
        IChargeable electric = (IChargeable) vehicle;
        int level = electric.getBatteryLevel();
        target = new JSpinner(new SpinnerNumberModel(Math.min(100, level + 1), level + 1, 100, 1));

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Capacity", new JLabel(electric.getBatteryCapacityKwh() + " kWh"));
        UiUtil.addRow(form, 1, "Current level", new JLabel(level + " %"));
        UiUtil.addRow(form, 2, "Charge up to (%)", target);
        UiUtil.addRow(form, 3, "Charging cost", cost);
        target.addChangeListener(e -> updateCost());

        JButton charge = UiUtil.button("Charge", this::charge);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 16, 10, 16));
        content.add(form, BorderLayout.CENTER);
        content.add(UiUtil.flow(charge, cancel), BorderLayout.SOUTH);
        setContentPane(content);
        updateCost();
        pack();
        setMinimumSize(new Dimension(380, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void updateCost() {
        try {
            cost.setText(UiUtil.money(ctx.vehicles().chargingCost(vehicle.getId(), (Integer) target.getValue())));
        } catch (RuntimeException e) {
            cost.setText(e.getMessage());
        }
    }

    private void charge() {
        int level = (Integer) target.getValue();
        double price = ctx.vehicles().chargeVehicle(actor, vehicle.getId(), level);
        UiUtil.showInfo(this, "Charged to " + level + "%.\nCharging cost: " + UiUtil.money(price));
        dispose();
    }
}
