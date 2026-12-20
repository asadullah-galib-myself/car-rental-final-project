package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.Role;
import com.carrental.model.User;
import com.carrental.service.UserService;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Add/edit user. For new users the login (first name / last name) is generated and previewed. */
public class UserDialog extends JDialog {
    private final AppContext ctx;
    private final User actor;
    private final User existing;
    private final boolean selfRegister;
    private final JTextField first = new JTextField(18);
    private final JTextField last = new JTextField(18);
    private final JTextField email = new JTextField(18);
    private final JTextField phone = new JTextField(18);
    private final JComboBox<Role> role = new JComboBox<>(Role.values());
    private final JLabel preview = new JLabel();
    private User result;

    /** existing == null creates a user; selfRegister creates a customer without an actor. */
    public UserDialog(Window owner, AppContext ctx, User actor, User existing, boolean selfRegister) {
        super(owner, existing == null ? (selfRegister ? "Register as customer" : "Add user") : "Edit user",
                ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.actor = actor;
        this.existing = existing;
        this.selfRegister = selfRegister;

        role.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(((Role) value).getDisplayName());
                return this;
            }
        });
        if (existing != null) {
            first.setText(existing.getFirstName());
            last.setText(existing.getLastName());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            role.setSelectedItem(existing.getRole());
        }
        if (existing != null || selfRegister) {
            role.setSelectedItem(existing != null ? existing.getRole() : Role.CUSTOMER);
            role.setEnabled(false);
        }
        UiUtil.onChange(first, this::updatePreview);
        UiUtil.onChange(last, this::updatePreview);

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "First name *", first);
        UiUtil.addRow(form, 1, "Last name *", last);
        UiUtil.addRow(form, 2, "E-mail", email);
        UiUtil.addRow(form, 3, "Phone", phone);
        UiUtil.addRow(form, 4, "Role", role);
        preview.setForeground(new Color(0x1f4f99));
        preview.setBorder(new EmptyBorder(8, 6, 4, 6));

        JButton save = UiUtil.button("Save", this::save);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(14, 16, 10, 16));
        content.add(form, BorderLayout.NORTH);
        content.add(preview, BorderLayout.CENTER);
        content.add(UiUtil.flow(save, cancel), BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(save);
        updatePreview();
        pack();
        setMinimumSize(new Dimension(520, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void updatePreview() {
        if (existing != null) {
            preview.setText("Login: " + existing.getUsername() + " (the login does not change when names are edited)");
        } else if (first.getText().isBlank() || last.getText().isBlank()) {
            preview.setText("Login is generated automatically: username = first name, password = last name.");
        } else {
            UserService.Credentials c = ctx.users().previewCredentials(first.getText(), last.getText());
            preview.setText("Generated login:  username = " + c.username() + "   |   password = " + c.password());
        }
    }

    private void save() {
        if (existing == null) {
            User created = selfRegister
                    ? ctx.users().registerCustomer(first.getText(), last.getText(), email.getText(), phone.getText())
                    : ctx.users().createUser(actor, (Role) role.getSelectedItem(), first.getText(), last.getText(),
                    email.getText(), phone.getText());
            result = created;
            UiUtil.showInfo(this, "Account created.\nUsername: " + created.getUsername()
                    + "\nPassword: " + User.defaultPassword(created.getLastName()));
        } else {
            existing.setFirstName(first.getText());
            existing.setLastName(last.getText());
            existing.setEmail(email.getText());
            existing.setPhone(phone.getText());
            ctx.users().updateUser(actor, existing);
            result = existing;
            UiUtil.showInfo(this, "User saved.");
        }
        dispose();
    }

    public User getResult() {
        return result;
    }
}
