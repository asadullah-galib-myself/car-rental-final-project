package com.carrental.ui;

import com.carrental.exception.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/** Shared Swing helpers: friendly messages, parsing and form layout. */
public final class UiUtil {
    private UiUtil() { }

    /** Shows a user-friendly message; stack traces are never shown. */
    public static void showError(Component parent, Throwable e) {
        String title;
        String message = e.getMessage();
        int type = JOptionPane.WARNING_MESSAGE;
        if (e instanceof ValidationException) {
            title = "Invalid input";
        } else if (e instanceof VehicleUnavailableException) {
            title = "Vehicle unavailable";
        } else if (e instanceof AuthenticationException) {
            title = "Access denied";
        } else if (e instanceof DatabaseException) {
            title = "Database error";
            type = JOptionPane.ERROR_MESSAGE;
            message = message + "\nPlease try again. If the problem continues, restart the application.";
            if (e.getCause() != null) {
                System.err.println("Database error: " + e.getCause().getMessage());
            }
        } else {
            title = "Unexpected error";
            type = JOptionPane.ERROR_MESSAGE;
            message = "Something went wrong. Please try again.";
            System.err.println("Unexpected error: " + e);
        }
        JOptionPane.showMessageDialog(parent, message, title, type);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Runs an action and reports any failure in a dialog. */
    public static void run(Component parent, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            showError(parent, e);
        }
    }

    public static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> run(button, action));
        return button;
    }

    public static double parseDouble(String text, String field) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
    }

    public static int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }

    public static Double optionalDouble(String text, String field) {
        return text == null || text.isBlank() ? null : parseDouble(text, field);
    }

    public static String money(double value) {
        return String.format("%.2f EUR", value);
    }

    public static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }

    public static JSpinner dateSpinner(LocalDate initial) {
        Date date = Date.from(initial.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    public static LocalDate dateOf(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static <E> JComboBox<Object> filterCombo(E[] values) {
        JComboBox<Object> combo = new JComboBox<>();
        combo.addItem("All");
        for (E value : values) {
            combo.addItem(value);
        }
        return combo;
    }

    public static <E> E selected(JComboBox<Object> combo, Class<E> type) {
        Object item = combo.getSelectedItem();
        return type.isInstance(item) ? type.cast(item) : null;
    }

    public static JPanel flow(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        for (Component c : components) {
            panel.add(c);
        }
        return panel;
    }

    public static void onChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }
}
