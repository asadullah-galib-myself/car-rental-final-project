package com.carrental.ui;

import com.carrental.AppContext;
import com.carrental.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Customer: view and edit own profile. */
public class ProfilePanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final User user;
    private final JLabel info = new JLabel();

    public ProfilePanel(AppContext ctx, User user) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.user = user;
        setBorder(new EmptyBorder(20, 24, 20, 24));
        info.setFont(info.getFont().deriveFont(15f));
        add(info, BorderLayout.NORTH);
        add(UiUtil.flow(UiUtil.button("Edit my profile", this::edit)), BorderLayout.CENTER);
    }

    private void edit() {
        new UserDialog(SwingUtilities.getWindowAncestor(this), ctx, user, user, false).setVisible(true);
        refresh();
    }

    @Override
    public void refresh() {
        info.setText("<html>" + UiUtil.html(user.showInformation()) + "<br><br><span style='color:gray'>"
                + user.getRolePermissions() + "</span></html>");
    }
}
