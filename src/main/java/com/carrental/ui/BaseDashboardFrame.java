package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Common window frame: header with role image, tabs, password change and logout. */
public abstract class BaseDashboardFrame extends JFrame {
    protected final AppContext ctx;
    protected final User user;
    private final JTabbedPane tabs = new JTabbedPane();
    private Runnable onLogout = () -> { };

    protected BaseDashboardFrame(AppContext ctx, User user, String title) {
        super(title);
        this.ctx = ctx;
        this.user = user;
        setIconImage(Images.icon("logo", 64).getImage());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel who = new JLabel("<html><b style='font-size:14px'>" + UiUtil.html(user.getFullName()) + "</b> &middot; "
                + user.getRole().getDisplayName() + "<br><span style='color:gray'>"
                + user.getRolePermissions() + "</span></html>", Images.forRole(user.getRole(), 48), SwingConstants.LEFT);
        who.setIconTextGap(12);
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 14, 10, 14));
        header.add(who, BorderLayout.WEST);
        header.add(UiUtil.flow(UiUtil.button("Change password", this::changePassword),
                UiUtil.button("Logout", this::logout)), BorderLayout.EAST);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof Refreshable r) {
                UiUtil.run(this, r::refresh);
            }
        });
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1180, area.width - 40), Math.min(700, area.height - 40));
        setLocationRelativeTo(null);
    }

    protected void addTab(String title, JComponent content) {
        tabs.addTab(title, content);
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    private void logout() {
        dispose();
        onLogout.run();
    }

    private void changePassword() {
        JPasswordField current = new JPasswordField(14);
        JPasswordField next = new JPasswordField(14);
        JPasswordField repeat = new JPasswordField(14);
        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Current password", current);
        UiUtil.addRow(form, 1, "New password", next);
        UiUtil.addRow(form, 2, "Repeat new password", repeat);
        if (JOptionPane.showConfirmDialog(this, form, "Change password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String newPassword = new String(next.getPassword());
        if (!newPassword.equals(new String(repeat.getPassword()))) {
            throw new com.carrental.exception.ValidationException("The new passwords do not match.");
        }
        ctx.users().changeOwnPassword(user, new String(current.getPassword()), newPassword);
        UiUtil.showInfo(this, "Your password was changed.");
    }
}
