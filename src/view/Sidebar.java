package view;

import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;
import view.theme.UiTheme;

/** The strip on the left, with one button for each section of the app. */
final class Sidebar extends JPanel {
    private final Map<Page, JButton> buttons = new EnumMap<>(Page.class);

    Sidebar(Consumer<Page> openPage) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(200, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER),
                UiTheme.padding(20, 12, 12, 12)));

        JPanel items = new JPanel(new GridLayout(0, 1, 0, 4));
        JLabel brand = UiTheme.label("Tickmark IMS", UiTheme.bold(18), UiTheme.TEXT);
        brand.setBorder(UiTheme.padding(0, 12, 8, 0));
        items.add(brand);
        for (Page page : Page.values()) {
            if (page.isSection()) {
                JButton button = UiTheme.button(page.getTitle(), () -> openPage.accept(page));
                button.setHorizontalAlignment(SwingConstants.LEFT);
                button.setBorder(UiTheme.padding(10, 12, 10, 12));
                buttons.put(page, button);
                items.add(button);
            }
        }
        add(items, BorderLayout.NORTH);
    }

    /** Highlights one section's button. */
    void select(Page section) {
        buttons.forEach((page, button) -> {
            button.setBackground(page == section ? UiTheme.HIGHLIGHT : UiTheme.BACKGROUND);
            button.setForeground(page == section ? UiTheme.TEXT : UiTheme.MUTED);
        });
    }
}
