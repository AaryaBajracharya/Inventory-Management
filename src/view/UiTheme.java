package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UiTheme {
    public static final Color CANVAS = new Color(0xF4F7FB);
    public static final Color SURFACE = new Color(0xFFFFFF);
    public static final Color SIDEBAR = new Color(0x172033);
    public static final Color SIDEBAR_SELECTED = new Color(0x2A67D5);
    public static final Color TEXT = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x69758A);
    public static final Color BORDER = new Color(0xDEE5EF);
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color GREEN = new Color(0x159A72);
    public static final Color AMBER = new Color(0xD97706);
    public static final Color RED = new Color(0xDC4C64);

    private UiTheme() {}

    public static void install() {
        javax.swing.UIManager.put("Panel.background", CANVAS);
        javax.swing.UIManager.put("OptionPane.background", CANVAS);
        javax.swing.UIManager.put("OptionPane.messageForeground", TEXT);
        javax.swing.UIManager.put("Label.font", font(13f));
        javax.swing.UIManager.put("Button.font", font(13f));
        javax.swing.UIManager.put("TextField.font", font(13f));
        javax.swing.UIManager.put("ComboBox.font", font(13f));
        javax.swing.UIManager.put("Table.font", font(13f));
        javax.swing.UIManager.put("TableHeader.font", font(12f));
    }

    public static Font font(float size) {
        return new Font("Segoe UI", Font.PLAIN, (int) size);
    }

    public static Font font(float size, int style) {
        return new Font("Segoe UI", style, (int) size);
    }

    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(font(12f, Font.BOLD));
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton primaryButton(String text) {
        JButton button = button(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return button;
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(SURFACE);
        field.setForeground(TEXT);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xEDF1F6));
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(new Color(0xE8F0FF));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 40));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, renderer);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(SURFACE);
    }

    public static JPanel card() {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return card;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(20f, Font.BOLD));
        label.setForeground(TEXT);
        return label;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setBackground(SURFACE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    public static void styleCheck(JCheckBox check) {
        check.setBackground(SURFACE);
        check.setForeground(TEXT);
    }
}
