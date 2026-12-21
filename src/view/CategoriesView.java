package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.CategoryModel;

public final class CategoriesView extends JPanel {
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[] {"ID", "Category"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(14);
    private Runnable addHandler;
    private IntConsumer renameHandler;
    private IntConsumer deleteHandler;
    private Consumer<String> searchHandler;

    public CategoriesView() {
        super(new BorderLayout(8, 8));
        setBackground(UiTheme.CANVAS);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setOpaque(false);
        JButton add = UiTheme.primaryButton("+ Add category");
        JButton rename = UiTheme.button("Rename");
        JButton delete = UiTheme.button("Delete");
        JButton search = UiTheme.button("Search");
        JButton showAll = UiTheme.button("Clear");
        UiTheme.styleTextField(searchField);
        controls.add(add);
        controls.add(rename);
        controls.add(delete);
        controls.add(searchField);
        controls.add(search);
        controls.add(showAll);
        add.addActionListener(event -> run(addHandler));
        rename.addActionListener(event -> withSelected(renameHandler));
        delete.addActionListener(event -> withSelected(deleteHandler));
        search.addActionListener(event -> runSearch(searchField.getText()));
        showAll.addActionListener(event -> runSearch(""));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        UiTheme.styleScrollPane(tableScroll);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));
        add(controls, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
    }

    public void setHandlers(Runnable add, IntConsumer rename, IntConsumer delete,
            Consumer<String> search) {
        addHandler = add;
        renameHandler = rename;
        deleteHandler = delete;
        searchHandler = search;
    }

    public void display(ArrayList<CategoryModel> categories) {
        tableModel.setRowCount(0);
        for (CategoryModel category : categories) {
            tableModel.addRow(new Object[] {category.getId(), category.getName()});
        }
    }

    public int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (Integer) table.getValueAt(row, 0);
    }

    private void withSelected(IntConsumer action) {
        int id = getSelectedId();
        if (id >= 0 && action != null) action.accept(id);
    }

    private void runSearch(String value) {
        if (searchHandler != null) searchHandler.accept(value);
    }

    private static void run(Runnable action) {
        if (action != null) action.run();
    }
}
