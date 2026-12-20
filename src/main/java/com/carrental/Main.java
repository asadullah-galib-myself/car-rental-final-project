package com.carrental;

import com.carrental.exception.DatabaseException;
import com.carrental.model.User;
import com.carrental.ui.*;
import com.carrental.util.DatabaseInitializer;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;

/** Application entry point: prepares the database and shows the login window. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            try {
                DatabaseInitializer.initialize();
            } catch (DatabaseException e) {
                UiUtil.showError(null, e);
                return;
            }
            showLogin(new AppContext());
        });
    }

    private static void showLogin(AppContext ctx) {
        LoginDialog login = new LoginDialog(ctx);
        login.setVisible(true);
        User user = login.getUser();
        if (user == null) {
            System.exit(0);
        }
        BaseDashboardFrame frame = switch (user.getRole()) {
            case ADMIN -> new AdminDashboardFrame(ctx, user);
            case MANAGER -> new ManagerDashboardFrame(ctx, user);
            case CUSTOMER -> new CustomerDashboardFrame(ctx, user);
        };
        frame.setOnLogout(() -> showLogin(ctx));
        frame.setVisible(true);
    }
}
