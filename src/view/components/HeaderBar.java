package view.components;

import java.awt.*;
import javax.swing.*;
import view.theme.UiTheme;

/** The bar above every main page: page title and alerts button. */
public final class HeaderBar extends JPanel {
    private final JLabel title = UiTheme.label("", UiTheme.bold(18), UiTheme.TEXT);

    public HeaderBar(NotificationButton notificationButton) {
        super(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                UiTheme.padding(6, 24, 6, 24)));
        add(title, BorderLayout.WEST);
        add(UiTheme.row(FlowLayout.RIGHT, notificationButton), BorderLayout.EAST);
    }

    public void setTitle(String pageTitle) {
        title.setText(pageTitle);
    }
}
