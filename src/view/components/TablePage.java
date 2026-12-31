package view.components;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import view.theme.UiTheme;

/**
 * A page with a toolbar of controls above a read-only, single-selection table.
 * The first column of each row is its key.
 */
public abstract class TablePage extends JPanel {
    protected final JTable table;
    private final DefaultTableModel tableModel;
    private final JPanel toolbar = new JPanel(new GridLayout(0, 1));
    private JPanel toolbarRow;

    protected TablePage(Object... columns) {
        super(new BorderLayout(8, 8));
        setBorder(UiTheme.padding(18, 24, 20, 24));

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        ((JLabel) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);

        newToolbarRow();
        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // ----- Toolbar -----

    /** Starts another toolbar row; controls added after this go on it. */
    protected final void newToolbarRow() {
        toolbarRow = UiTheme.row(FlowLayout.LEFT);
        toolbar.add(toolbarRow);
    }

    /** Adds any component to the toolbar, in order. */
    protected final void addControl(Component component) {
        UiTheme.addToRow(toolbarRow, component);
    }

    /** Adds a highlighted toolbar button. */
    protected final JButton addPrimaryButton(String label, Runnable onClick) {
        JButton button = UiTheme.primaryButton(label, onClick);
        addControl(button);
        return button;
    }

    protected final JButton addButton(String label, Runnable onClick) {
        JButton button = UiTheme.button(label, onClick);
        addControl(button);
        return button;
    }

    /** Adds a search box with Search and Clear buttons. Clearing searches for "". */
    protected final JTextField addSearch(Consumer<String> onSearch) {
        JTextField searchField = new JTextField(16);
        addControl(searchField);
        addButton("Search", () -> onSearch.accept(searchField.getText()));
        addButton("Clear", () -> {
            searchField.setText("");
            onSearch.accept("");
        });
        return searchField;
    }

    /** Removes the toolbar's space, for a table without controls. */
    protected final void hideToolbar() {
        toolbar.setVisible(false);
    }

    // ----- Table -----

    /** Replaces the table's contents with one row per item. */
    protected final <T> void showRows(List<T> items, Function<T, Object[]> toRow) {
        tableModel.setRowCount(0);
        for (T item : items) {
            tableModel.addRow(toRow.apply(item));
        }
    }

    /** The first-column value of the selected row, or null if nothing is selected. */
    protected final Object getSelectedKey() {
        int row = table.getSelectedRow();
        // Read from the model: dragging a column header changes the table's own column order.
        return row < 0 ? null : tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    /** The selected row's numeric ID, or -1 if nothing is selected. */
    protected final int getSelectedId() {
        Object key = getSelectedKey();
        return key == null ? -1 : (Integer) key;
    }

    /** Runs an action on the selected row's ID; does nothing if no row is selected. */
    protected final void withSelectedId(IntConsumer action) {
        int id = getSelectedId();
        if (id >= 0) {
            action.accept(id);
        }
    }
}
