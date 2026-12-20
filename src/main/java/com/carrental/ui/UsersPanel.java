package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.Role;
import com.carrental.model.User;
import java.awt.*;
import javax.swing.*;

/** Administrator: search, filter, add, edit, delete users. */
public class UsersPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User actor;
    private final JTextField search = new JTextField(14);
    private final JComboBox<Object> roleFilter = UiUtil.filterCombo(Role.values());
    private final EntityTable<User> table = new EntityTable<>(
            new String[]{"ID", "Name", "Username", "Role", "E-mail", "Phone"},
            u -> new Object[]{u.getId(), u.getFullName(), u.getUsername(), u.getRole().getDisplayName(),
                    u.getEmail() == null ? "" : u.getEmail(), u.getPhone() == null ? "" : u.getPhone()});

    public UsersPanel(AppContext ctx, User actor) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.actor = actor;
        JButton clear = UiUtil.button("Clear", () -> {
            search.setText("");
            roleFilter.setSelectedIndex(0);
            refresh();
        });
        add(UiUtil.flow(new JLabel("Search:"), search, new JLabel("Role:"), roleFilter,
                UiUtil.button("Search", this::refresh), clear), BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(UiUtil.flow(
                UiUtil.button("Add user", () -> open(null)),
                UiUtil.button("Edit", () -> open(table.requireSelected())),
                UiUtil.button("Delete", this::delete),
                UiUtil.button("Reset password", this::reset)), BorderLayout.SOUTH);
    }

    private void open(User existing) {
        new UserDialog(SwingUtilities.getWindowAncestor(this), ctx, actor, existing, false).setVisible(true);
        refresh();
    }

    private void delete() {
        User selected = table.requireSelected();
        if (UiUtil.confirm(this, "Delete " + selected.getFullName() + "?")) {
            ctx.users().deleteUser(actor, selected.getId());
            refresh();
        }
    }

    private void reset() {
        User selected = table.requireSelected();
        if (UiUtil.confirm(this, "Reset the password of " + selected.getFullName() + " to their last name?")) {
            ctx.users().resetPassword(actor, selected.getId());
            UiUtil.showInfo(this, "Password reset.");
        }
    }

    @Override
    public void refresh() {
        table.setItems(ctx.users().search(actor, search.getText(), UiUtil.selected(roleFilter, Role.class)));
    }
}
