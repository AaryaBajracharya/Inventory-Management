package view.theme;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;

/** The black, white and grey look of the app: defaults for every component, and a few helpers. */
public final class UiTheme {
    public static final Color BACKGROUND = Color.WHITE;
    public static final Color TEXT = new Color(0x1A1A1A);
    public static final Color MUTED = new Color(0x6B6B6B);
    public static final Color BORDER = new Color(0xE2E2E2);
    public static final Color HIGHLIGHT = new Color(0xF2F2F2);
    public static final Color TILE = new Color(0xF5F5F5);
    public static final Color TILE_HOVER = new Color(0xE9E9E9);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private UiTheme() {}

    /** Sets the default colours, fonts and borders; call once before creating any window. */
    public static void install() {
        MetalLookAndFeel.setCurrentTheme(new GreyTheme());
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException exception) {
            throw new IllegalStateException(exception);
        }
        Border line = BorderFactory.createLineBorder(BORDER);
        Border field = BorderFactory.createCompoundBorder(line, padding(7, 10, 7, 10));
        Border cell = padding(0, 10, 0, 10);
        Object[] defaults = {
            "TextField.border", field,
            "TextField.inactiveBackground", HIGHLIGHT,
            "PasswordField.border", field,
            "ComboBox.background", BACKGROUND,
            "PopupMenu.border", line,
            "ScrollPane.border", line,
            "Table.scrollPaneBorder", line,
            "Table.gridColor", HIGHLIGHT,
            "Table.selectionBackground", HIGHLIGHT,
            "Table.selectionForeground", TEXT,
            "Table.cellNoFocusBorder", cell,
            "Table.focusCellHighlightBorder", cell,
            "TableHeader.foreground", MUTED,
            "TableHeader.cellBorder", BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), padding(10, 10, 10, 10)),
        };
        UIManager.getDefaults().putDefaults(defaults);
    }

    /** Swing's built-in theme with its blue tints and gradients replaced by flat greys. */
    private static final class GreyTheme extends OceanTheme {
        private static final FontUIResource FONT = new FontUIResource(font(13));

        @Override protected ColorUIResource getPrimary1() { return new ColorUIResource(MUTED); }
        @Override protected ColorUIResource getPrimary2() { return new ColorUIResource(0xCCCCCC); }
        @Override protected ColorUIResource getPrimary3() { return new ColorUIResource(BORDER); }
        @Override protected ColorUIResource getSecondary1() { return new ColorUIResource(0xC8C8C8); }
        @Override protected ColorUIResource getSecondary2() { return new ColorUIResource(BORDER); }
        @Override protected ColorUIResource getSecondary3() { return new ColorUIResource(BACKGROUND); }
        @Override protected ColorUIResource getBlack() { return new ColorUIResource(TEXT); }
        @Override public FontUIResource getControlTextFont() { return FONT; }
        @Override public FontUIResource getUserTextFont() { return FONT; }

        @Override
        public void addCustomEntriesToTable(UIDefaults table) {
            super.addCustomEntriesToTable(table);
            ColorUIResource flat = new ColorUIResource(HIGHLIGHT);
            for (String component : new String[] {"Button", "CheckBox", "ScrollBar"}) {
                table.put(component + ".gradient", Arrays.asList(0.3f, 0f, flat, flat, flat));
            }
        }
    }

    // ----- Fonts and spacing -----

    public static Font font(int size) { return new Font("Segoe UI", Font.PLAIN, size); }

    public static Font bold(int size) { return new Font("Segoe UI", Font.BOLD, size); }

    /** Empty space around a component. */
    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    // ----- Components -----

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JButton button(String text, Runnable onClick) {
        return button(text, onClick, TEXT, BACKGROUND, BORDER);
    }

    /** A solid black button, for the main action on a page. */
    public static JButton primaryButton(String text, Runnable onClick) {
        return button(text, onClick, BACKGROUND, TEXT, TEXT);
    }

    private static JButton button(
            String text, Runnable onClick, Color color, Color background, Color border) {
        JButton button = new JButton(text);
        button.setForeground(color);
        button.setBackground(background);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), padding(7, 14, 7, 14)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> onClick.run());
        return button;
    }

    /** A row of components, 8 pixels apart; {@code align} is a FlowLayout constant. */
    public static JPanel row(int align, Component... components) {
        JPanel row = new JPanel(new FlowLayout(align, 0, 8));
        for (Component component : components) {
            addToRow(row, component);
        }
        return row;
    }

    public static void addToRow(JPanel row, Component component) {
        if (row.getComponentCount() > 0) {
            row.add(Box.createHorizontalStrut(8));
        }
        row.add(component);
    }

    // ----- Formatting -----

    public static String money(double amount) { return String.format("%.2f", amount); }

    public static String dateTime(LocalDateTime time) { return DATE_FORMAT.format(time); }
}
