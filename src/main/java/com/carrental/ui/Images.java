package com.carrental.ui;

import com.carrental.model.Role;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

/** Loads the role images from the classpath. */
public final class Images {
    private Images() { }

    public static ImageIcon icon(String name, int size) {
        URL url = Images.class.getResource("/images/" + name + ".png");
        if (url == null) {
            return new ImageIcon();
        }
        return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    public static ImageIcon forRole(Role role, int size) {
        return icon(role.name().toLowerCase(), size);
    }
}
