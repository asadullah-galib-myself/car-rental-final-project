package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.exception.ValidationException;
import com.carrental.model.Rental;
import com.carrental.model.User;
import com.carrental.model.Vehicle;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Book a vehicle with a live price calculation. customers == null means "book for myself". */
public class BookingDialog extends JDialog {
    private final AppContext ctx;
    private final User actor;
    private final JComboBox<Vehicle> vehicle;
    private final JComboBox<User> customer;
    private final JSpinner start = UiUtil.dateSpinner(LocalDate.now().plusDays(1));
    private final JSpinner end = UiUtil.dateSpinner(LocalDate.now().plusDays(4));
    private final JLabel price = new JLabel();

    public BookingDialog(Window owner, AppContext ctx, User actor, List<Vehicle> vehicles,
                         Vehicle preselected, List<User> customers) {
        super(owner, "Book a vehicle", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.actor = actor;
        vehicle = new JComboBox<>(vehicles.toArray(new Vehicle[0]));
        if (preselected != null) {
            vehicle.setSelectedItem(preselected);
        }
        customer = customers == null ? null : new JComboBox<>(customers.toArray(new User[0]));

        JPanel form = new JPanel(new GridBagLayout());
        int row = 0;
        if (customer != null) {
            UiUtil.addRow(form, row++, "Customer", customer);
        }
        UiUtil.addRow(form, row++, "Vehicle", vehicle);
        UiUtil.addRow(form, row++, "Pick-up date", start);
        UiUtil.addRow(form, row, "Return date", end);
        price.setFont(price.getFont().deriveFont(Font.BOLD, 14f));
        price.setBorder(new EmptyBorder(10, 6, 6, 6));

        vehicle.addActionListener(e -> refreshPrice());
        start.addChangeListener(e -> refreshPrice());
        end.addChangeListener(e -> refreshPrice());

        JButton book = UiUtil.button("Book", this::book);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 16, 10, 16));
        content.add(form, BorderLayout.NORTH);
        content.add(price, BorderLayout.CENTER);
        content.add(UiUtil.flow(book, cancel), BorderLayout.SOUTH);
        setContentPane(content);
        refreshPrice();
        pack();
        setMinimumSize(new Dimension(480, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void refreshPrice() {
        try {
            Vehicle selected = (Vehicle) vehicle.getSelectedItem();
            LocalDate from = UiUtil.dateOf(start);
            LocalDate to = UiUtil.dateOf(end);
            double total = ctx.rentals().estimate(selected.getId(), from, to);
            price.setText(String.format("%d day(s)  ->  total %.2f EUR  (%s)",
                    ChronoUnit.DAYS.between(from, to), total, selected.getType()));
            price.setForeground(new Color(0x1f7a3d));
        } catch (RuntimeException e) {
            price.setText(e.getMessage());
            price.setForeground(new Color(0xb03a2e));
        }
    }

    private void book() {
        if (vehicle.getSelectedItem() == null) {
            throw new ValidationException("Choose a vehicle.");
        }
        int customerId = customer == null ? actor.getId() : ((User) customer.getSelectedItem()).getId();
        Rental rental = ctx.rentals().book(actor, customerId, ((Vehicle) vehicle.getSelectedItem()).getId(),
                UiUtil.dateOf(start), UiUtil.dateOf(end));
        UiUtil.showInfo(this, String.format("Booking #%d created for %s.\nTotal: %.2f EUR. Status: %s "
                + "(waiting for approval).", rental.getId(), rental.getStartDate(), rental.getTotalPrice(),
                rental.getStatus()));
        dispose();
    }
}
