package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.ProductModel;

public final class InventoryView extends JPanel {
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Model No", "Name", "Brand", "Category", "Subcategory",
                    "MRP", "Wholesale", "Stock", "Reorder at"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(16);
    private final JTextField categoryFilterField = new JTextField(10);
    private final JTextField brandFilterField = new JTextField(10);
    private final JCheckBox lowStockOnly = new JCheckBox("Low stock only");
    private final JComboBox<String> sort = new JComboBox<>(
            new String[] {"Name", "Brand", "MRP", "Stock"});
    private Runnable addHandler;
    private IntConsumer editHandler;
    private IntConsumer deleteHandler;
    private Consumer<String> searchHandler;
    private Consumer<String> sortHandler;
    private Consumer<HomeView.FilterInput> filterHandler;

    public InventoryView() {
        super(new BorderLayout(8, 8));
        setBackground(UiTheme.CANVAS);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setOpaque(false);
        JButton add = UiTheme.primaryButton("+ Add product");
        JButton edit = UiTheme.button("Edit");
        JButton delete = UiTheme.button("Delete");
        JButton search = UiTheme.button("Search");
        JButton clear = UiTheme.button("Clear");
        JButton sortButton = UiTheme.button("Sort");
        JButton filter = UiTheme.primaryButton("Apply filter");
        UiTheme.styleTextField(searchField);
        UiTheme.styleTextField(categoryFilterField);
        UiTheme.styleTextField(brandFilterField);
        UiTheme.styleCombo(sort);
        UiTheme.styleCheck(lowStockOnly);
        controls.add(add);
        controls.add(edit);
        controls.add(delete);
        controls.add(searchField);
        controls.add(search);
        controls.add(clear);
        controls.add(new JLabel("Sort by:"));
        controls.add(sort);
        controls.add(sortButton);
        controls.add(new JLabel("Category:"));
        controls.add(categoryFilterField);
        controls.add(new JLabel("Brand:"));
        controls.add(brandFilterField);
        controls.add(lowStockOnly);
        controls.add(filter);
        add.addActionListener(event -> run(addHandler));
        edit.addActionListener(event -> withSelected(editHandler));
        delete.addActionListener(event -> withSelected(deleteHandler));
        search.addActionListener(event -> runSearch(searchField.getText()));
        clear.addActionListener(event -> runSearch(""));
        sortButton.addActionListener(event -> {
            if (sortHandler != null) sortHandler.accept((String) sort.getSelectedItem());
        });
        filter.addActionListener(event -> {
            if (filterHandler != null) {
                filterHandler.accept(new HomeView.FilterInput(
                        categoryFilterField.getText(), brandFilterField.getText(),
                        lowStockOnly.isSelected()));
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        UiTheme.styleScrollPane(tableScroll);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));
        add(controls, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
    }

    public void setHandlers(Runnable add, IntConsumer edit, IntConsumer delete,
            Consumer<String> search, Consumer<String> sort) {
        addHandler = add;
        editHandler = edit;
        deleteHandler = delete;
        searchHandler = search;
        sortHandler = sort;
    }

    public void setFilterHandler(Consumer<HomeView.FilterInput> filter) {
        filterHandler = filter;
    }

    public void display(ArrayList<ProductModel> products) {
        tableModel.setRowCount(0);
        for (ProductModel product : products) {
            tableModel.addRow(new Object[] {
                product.getId(), product.getModelNo(), product.getName(), product.getBrand(),
                product.getCategory(), product.getSubcategory(),
                String.format("%.2f", product.getMrp()),
                String.format("%.2f", product.getWholesalePrice()),
                product.getStock(), product.getReorderThreshold()
            });
        }
    }

    /** Clears any search or filter so the table lists every product. */
    public void showAll() {
        searchField.setText("");
        categoryFilterField.setText("");
        brandFilterField.setText("");
        lowStockOnly.setSelected(false);
        runSearch("");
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
