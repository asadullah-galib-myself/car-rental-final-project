package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;

/** Customer: find vehicles that are free in a period, see the estimated price and book. */
public class BrowsePanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User user;
    private final JSpinner start = UiUtil.dateSpinner(LocalDate.now().plusDays(1));
    private final JSpinner end = UiUtil.dateSpinner(LocalDate.now().plusDays(4));
    private final JTextField search = new JTextField(10);
    private final JTextField maxPrice = new JTextField(5);
    private final JComboBox<Object> typeFilter = UiUtil.filterCombo(VehicleType.values());
    private int days = 1;
    private final EntityTable<Vehicle> table = new EntityTable<>(
            new String[]{"ID", "Vehicle", "Type", "Year", "Rate/day", "Discount %", "Estimated total (EUR)"},
            v -> new Object[]{v.getId(), v.getDisplayName(), v.getType(), v.getYear(),
                    String.format("%.2f", v.getDailyRate()), String.format("%.0f", v.getDiscountPct()),
                    String.format("%.2f", v.calculateRentalPrice(days))});

    public BrowsePanel(AppContext ctx, User user) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.user = user;
        JButton clear = UiUtil.button("Clear", () -> {
            search.setText("");
            maxPrice.setText("");
            typeFilter.setSelectedIndex(0);
            refresh();
        });
        add(UiUtil.flow(new JLabel("From:"), start, new JLabel("To:"), end, new JLabel("Search:"), search,
                new JLabel("Type:"), typeFilter, new JLabel("Max EUR/day:"), maxPrice,
                UiUtil.button("Search", this::refresh), clear), BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(UiUtil.flow(UiUtil.button("Book selected vehicle", this::book)), BorderLayout.SOUTH);
    }

    private void book() {
        Vehicle selected = table.requireSelected();
        new BookingDialog(SwingUtilities.getWindowAncestor(this), ctx, user, List.of(selected), selected, null)
                .setVisible(true);
        refresh();
    }

    @Override
    public void refresh() {
        LocalDate from = UiUtil.dateOf(start);
        LocalDate to = UiUtil.dateOf(end);
        List<Vehicle> found = ctx.vehicles().browseAvailable(from, to, search.getText(),
                UiUtil.selected(typeFilter, VehicleType.class), UiUtil.optionalDouble(maxPrice.getText(), "Max price"));
        days = (int) ChronoUnit.DAYS.between(from, to);
        table.setItems(found);
    }
}
