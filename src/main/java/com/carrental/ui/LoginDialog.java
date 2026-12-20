package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Login window; returns the authenticated user or null if closed. */
public class LoginDialog extends JDialog {
    private final AppContext ctx;
    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private User user;

    public LoginDialog(AppContext ctx) {
        super((Frame) null, "Car Rental System - Login", true);
        this.ctx = ctx;
        setIconImage(Images.icon("logo", 64).getImage());

        JLabel title = new JLabel("Car Rental System", Images.icon("logo", 72), SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setIconTextGap(14);

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Username", username);
        UiUtil.addRow(form, 1, "Password", password);

        JButton login = UiUtil.button("Login", this::login);
        JButton register = UiUtil.button("New customer? Register", this::register);
        getRootPane().setDefaultButton(login);

        JLabel hint = new JLabel("<html><span style='color:gray'>Demo logins: admin / admin123 &middot; "
                + "Jonas / Jonaitis (manager) &middot; Petras / Petraitis (customer)</span></html>");

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(new EmptyBorder(18, 22, 16, 22));
        content.add(title, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.add(form, BorderLayout.CENTER);
        center.add(UiUtil.flow(login, register), BorderLayout.SOUTH);
        content.add(center, BorderLayout.CENTER);
        content.add(hint, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void login() {
        try {
            user = ctx.auth().login(username.getText(), new String(password.getPassword()));
            dispose();
        } catch (RuntimeException e) {
            UiUtil.showError(this, e);
            password.setText("");
            password.requestFocusInWindow();
        }
    }

    private void register() {
        UserDialog dialog = new UserDialog(this, ctx, null, null, true);
        dialog.setVisible(true);
        if (dialog.getResult() != null) {
            username.setText(dialog.getResult().getUsername());
            password.requestFocusInWindow();
        }
    }

    public User getUser() {
        return user;
    }
}
