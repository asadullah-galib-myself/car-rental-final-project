package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.exception.ValidationException;
import com.carrental.model.User;
import com.carrental.model.Vehicle;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Schedule maintenance for a vehicle. */
public class MaintenanceDialog extends JDialog {
    private final AppContext ctx;
    private final User actor;
    private final JComboBox<Vehicle> vehicle;
    private final JSpinner date = UiUtil.dateSpinner(LocalDate.now());
    private final JTextField description = new JTextField(22);
    private final JTextField cost = new JTextField("0");

    public MaintenanceDialog(Window owner, AppContext ctx, User actor, List<Vehicle> vehicles, Vehicle preselected) {
        super(owner, "Schedule maintenance", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.actor = actor;
        vehicle = new JComboBox<>(vehicles.toArray(new Vehicle[0]));
        if (preselected != null) {
            vehicle.setSelectedItem(preselected);
        }
        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Vehicle", vehicle);
        UiUtil.addRow(form, 1, "Service date", date);
        UiUtil.addRow(form, 2, "Description *", description);
        UiUtil.addRow(form, 3, "Estimated cost (EUR)", cost);

        JButton save = UiUtil.button("Schedule", this::save);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 16, 10, 16));
        content.add(form, BorderLayout.CENTER);
        content.add(UiUtil.flow(save, cancel), BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(owner);
    }

    private void save() {
        Vehicle selected = (Vehicle) vehicle.getSelectedItem();
        if (selected == null) {
            throw new ValidationException("Choose a vehicle.");
        }
        ctx.maintenance().schedule(actor, selected.getId(), UiUtil.dateOf(date), description.getText(),
                UiUtil.parseDouble(cost.getText(), "Cost"));
        UiUtil.showInfo(this, "Maintenance scheduled for " + selected.getDisplayName() + ".");
        dispose();
    }
}
