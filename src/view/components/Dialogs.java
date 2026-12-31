package view.components;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** The message boxes used across the app, centred on the window they belong to. */
public final class Dialogs {
    private Dialogs() {}

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getRoot(parent), message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        showError(parent, "Inventory Management System", message);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(
                SwingUtilities.getRoot(parent), message, title, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
