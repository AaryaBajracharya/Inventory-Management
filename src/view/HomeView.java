package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Box;
import model.CategoryModel;
import model.OrderModel;
import model.ProductModel;
import model.StockTransferModel;

public final class HomeView extends JFrame {
    private final DashboardView dashboardView = new DashboardView();
    private final InventoryView inventoryView = new InventoryView();
    private final CategoriesView categoriesView = new CategoriesView();
    private final OrdersView ordersView = new OrdersView();
    private final TransfersView transfersView = new TransfersView();
    private final JLabel statusLabel = new JLabel("Ready");
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private final JLabel pageTitle = new JLabel("Dashboard");
    private JButton selectedNav;
    private JButton stockNav;

    public HomeView() {
        setTitle("StockFlow | Inventory Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 650));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.CANVAS);
        root.add(sidebar(), BorderLayout.WEST);

        content.setBackground(UiTheme.CANVAS);
        content.add(dashboardView, "Dashboard");
        content.add(inventoryView, "Inventory");
        content.add(categoriesView, "Categories");
        content.add(ordersView, "Orders");
        content.add(transfersView, "Transfers");

        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(UiTheme.CANVAS);
        main.add(header(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        main.add(statusBar(), BorderLayout.SOUTH);
        root.add(main, BorderLayout.CENTER);
        add(root);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        dashboardView.setOpenStockHandler(() -> {
            stockNav.doClick(0);
            inventoryView.showAll();
        });
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(UiTheme.SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));

        JLabel brand = new JLabel("StockFlow");
        brand.setFont(UiTheme.font(22f, java.awt.Font.BOLD));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 10, 28, 0));
        sidebar.add(brand);

        sidebar.add(navButton("Dashboard", "Overview"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        stockNav = navButton("Inventory", "Stock");
        sidebar.add(stockNav);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        sidebar.add(navButton("Categories", "Categories"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        sidebar.add(navButton("Orders", "FIFO orders"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        sidebar.add(navButton("Transfers", "Stock moves"));
        sidebar.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("<html><b>Inventory workspace</b><br>Local data</html>");
        footer.setFont(UiTheme.font(11f));
        footer.setForeground(new Color(0xAEB8CB));
        footer.setBorder(BorderFactory.createEmptyBorder(12, 10, 0, 10));
        sidebar.add(footer);
        return sidebar;
    }

    private JButton navButton(String cardName, String label) {
        JButton button = new JButton(label);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UiTheme.font(13f, java.awt.Font.BOLD));
        button.setForeground(new Color(0xCDD5E5));
        button.setBackground(UiTheme.SIDEBAR);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.addActionListener(event -> {
            if (selectedNav != null) {
                selectedNav.setBackground(UiTheme.SIDEBAR);
                selectedNav.setForeground(new Color(0xCDD5E5));
            }
            selectedNav = button;
            button.setBackground(UiTheme.SIDEBAR_SELECTED);
            button.setForeground(Color.WHITE);
            pageTitle.setText(cardName.equals("Orders") ? "Orders" : label);
            contentLayout.show(content, cardName);
        });
        if (selectedNav == null) {
            selectedNav = button;
            button.setBackground(UiTheme.SIDEBAR_SELECTED);
            button.setForeground(Color.WHITE);
        }
        return button;
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 68));
        header.setBackground(UiTheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(0, 26, 0, 26)));
        pageTitle.setFont(UiTheme.font(20f, java.awt.Font.BOLD));
        pageTitle.setForeground(UiTheme.TEXT);
        header.add(pageTitle, BorderLayout.WEST);
        JLabel workspace = new JLabel("  Main workspace  ");
        workspace.setOpaque(true);
        workspace.setBackground(UiTheme.CANVAS);
        workspace.setForeground(UiTheme.MUTED);
        workspace.setFont(UiTheme.font(12f));
        workspace.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        header.add(workspace, BorderLayout.EAST);
        return header;
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(7, 26, 7, 26)));
        statusLabel.setForeground(UiTheme.MUTED);
        statusLabel.setFont(UiTheme.font(11f));
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    public void setProductHandlers(
            Runnable add, IntConsumer edit, IntConsumer delete,
            Consumer<String> search, Consumer<String> sort,
            Runnable undo, Runnable redo) {
        inventoryView.setHandlers(add, edit, delete, search, sort);
        dashboardView.setHandlers(undo, redo);
    }

    public void setProductFilterHandler(Consumer<FilterInput> filter) {
        inventoryView.setFilterHandler(filter);
    }

    public void setCategoryHandlers(
            Runnable add, IntConsumer rename, IntConsumer delete, Consumer<String> search) {
        categoriesView.setHandlers(add, rename, delete, search);
    }

    public void setOrderHandlers(Runnable add, Runnable process, Runnable peek) {
        ordersView.setHandlers(add, process, peek);
    }

    public void setTransferHandlers(
            Runnable add, IntConsumer complete, IntConsumer cancel, IntConsumer remove,
            Runnable previous, Runnable next) {
        transfersView.setHandlers(add, complete, cancel, remove, previous, next);
    }

    public void displayProducts(ArrayList<ProductModel> products) {
        inventoryView.display(products);
    }

    public void displayCategories(ArrayList<CategoryModel> categories) {
        categoriesView.display(categories);
    }

    public void displayOrders(
            ArrayList<OrderModel> pending, ArrayList<OrderModel> processed) {
        ordersView.display(pending, processed);
    }

    public void displayTransfers(LinkedList<StockTransferModel> transfers, int currentIndex) {
        transfersView.display(transfers, currentIndex);
    }

    public void displayDashboard(
            int totalProducts, int pendingOrders, int lowStock, int transfers,
            ArrayList<ProductModel> lowStockProducts,
            LinkedList<StockTransferModel> recentTransfers) {
        dashboardView.display(totalProducts, pendingOrders, lowStock, transfers,
                lowStockProducts, recentTransfers);
    }

    public void displayTotals(long totalStock, double credit, double debit) {
        dashboardView.displayTotals(totalStock, credit, debit);
    }

    public void displayActionHistory(ArrayList<String> entries, boolean canUndo, boolean canRedo) {
        dashboardView.displayActionHistory(entries, canUndo, canRedo);
    }

    public void showStatus(String message) { statusLabel.setText("DSA / Status: " + message); }

    public Optional<ProductInput> promptProduct(
            ProductModel product, ArrayList<CategoryModel> categories) {
        JTextField modelNo = new JTextField(product == null ? "" : product.getModelNo());
        JTextField name = new JTextField(product == null ? "" : product.getName());
        JTextField brand = new JTextField(product == null ? "" : product.getBrand());
        JComboBox<String> category = new JComboBox<>();
        category.setEditable(true);
        for (CategoryModel item : categories) {
            category.addItem(item.getName());
        }
        if (product != null) {
            category.setSelectedItem(product.getCategory());
        }
        JTextField subcategory = new JTextField(product == null ? "" : product.getSubcategory());
        JTextField mrp = new JTextField(product == null ? "" : Double.toString(product.getMrp()));
        JTextField wholesale = new JTextField(
                product == null ? "" : Double.toString(product.getWholesalePrice()));
        JTextField stock = new JTextField(product == null ? "" : Integer.toString(product.getStock()));
        JTextField threshold = new JTextField(
                product == null ? "" : Integer.toString(product.getReorderThreshold()));
        JPanel fields = form(
                "Model No", modelNo, "Product name", name, "Brand", brand,
                "Category", category, "Subcategory", subcategory, "MRP", mrp,
                "Wholesale price", wholesale, "Stock", stock, "Reorder threshold", threshold);
        int result = JOptionPane.showConfirmDialog(
                this, new JScrollPane(fields), product == null ? "Add Product" : "Edit Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ProductInput(
                    modelNo.getText(), name.getText(), brand.getText(),
                    String.valueOf(category.getSelectedItem()), subcategory.getText(),
                    Double.parseDouble(mrp.getText().trim()),
                    Double.parseDouble(wholesale.getText().trim()),
                    Integer.parseInt(stock.getText().trim()),
                    Integer.parseInt(threshold.getText().trim())));
        } catch (NumberFormatException exception) {
            showError("MRP and wholesale price must be numbers; stock fields must be whole numbers.");
            return Optional.empty();
        }
    }

    public Optional<String> promptCategory(String title, String initialValue) {
        String value = (String) JOptionPane.showInputDialog(
                this, "Category name:", title, JOptionPane.PLAIN_MESSAGE,
                null, null, initialValue);
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(value);
    }

    public boolean confirmDeleteCategory(String name) {
        return JOptionPane.showConfirmDialog(this, "Delete category \"" + name + "\"?",
                "Confirm category deletion", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public Optional<OrderInput> promptOrder(ArrayList<ProductModel> products) {
        if (products.isEmpty()) {
            showError("Add a product before creating an order.");
            return Optional.empty();
        }
        JTextField customer = new JTextField();
        ArrayList<OrderFormRow> rows = new ArrayList<>();
        JPanel rowsPanel = new JPanel();
        rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));
        Runnable addRow = () -> {
            OrderFormRow row = new OrderFormRow(products);
            rows.add(row);
            row.removeButton.addActionListener(event -> {
                rows.remove(row);
                rowsPanel.remove(row.panel);
                rowsPanel.revalidate();
                rowsPanel.repaint();
            });
            rowsPanel.add(row.panel);
            rowsPanel.revalidate();
        };
        addRow.run();
        JButton addItem = new JButton("Add another item");
        addItem.addActionListener(event -> addRow.run());
        JPanel orderForm = new JPanel(new BorderLayout(8, 8));
        orderForm.add(form("Customer", customer), BorderLayout.NORTH);
        orderForm.add(new JScrollPane(rowsPanel), BorderLayout.CENTER);
        orderForm.add(addItem, BorderLayout.SOUTH);
        orderForm.setPreferredSize(new Dimension(560, 300));
        if (JOptionPane.showConfirmDialog(this, orderForm, "Enqueue Order",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        try {
            ArrayList<OrderLineInput> items = new ArrayList<>();
            for (OrderFormRow row : rows) {
                ProductModel selected = (ProductModel) row.product.getSelectedItem();
                items.add(new OrderLineInput(selected.getId(),
                        Integer.parseInt(row.quantity.getText().trim())));
            }
            return Optional.of(new OrderInput(customer.getText(), items));
        } catch (NumberFormatException exception) {
            showError("Every order quantity must be a whole number.");
            return Optional.empty();
        }
    }

    private JComboBox<ProductModel> productCombo(ArrayList<ProductModel> products) {
        JComboBox<ProductModel> combo = new JComboBox<>(products.toArray(new ProductModel[0]));
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof ProductModel) {
                    ProductModel item = (ProductModel) value;
                    setText(item.getModelNo() + " — " + item.getName()
                            + " (stock " + item.getStock() + ")");
                }
                return this;
            }
        });
        return combo;
    }

    private final class OrderFormRow {
        private final JComboBox<ProductModel> product;
        private final JTextField quantity = new JTextField("1", 5);
        private final JButton removeButton = new JButton("Remove");
        private final JPanel panel = new JPanel(new BorderLayout(8, 0));

        private OrderFormRow(ArrayList<ProductModel> products) {
            product = productCombo(products);
            panel.add(product, BorderLayout.CENTER);
            JPanel quantityControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            quantityControls.add(new JLabel("Qty"));
            quantityControls.add(quantity);
            quantityControls.add(removeButton);
            panel.add(quantityControls, BorderLayout.EAST);
        }
    }

    public Optional<TransferInput> promptTransfer(
            ArrayList<ProductModel> products, ArrayList<String> locations) {
        if (products.isEmpty()) {
            showError("Add a product before creating a transfer.");
            return Optional.empty();
        }
        JComboBox<ProductModel> product = productCombo(products);
        JComboBox<String> source = new JComboBox<>(locations.toArray(new String[0]));
        JComboBox<String> destination = new JComboBox<>(locations.toArray(new String[0]));
        source.setEditable(true);
        destination.setEditable(true);
        destination.setSelectedItem("Branch");
        JTextField quantity = new JTextField("1");
        JPanel fields = form("Product", product, "Quantity", quantity,
                "Source", source, "Destination", destination);
        if (JOptionPane.showConfirmDialog(this, fields, "Create Stock Transfer",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        try {
            ProductModel selected = (ProductModel) product.getSelectedItem();
            return Optional.of(new TransferInput(selected.getId(),
                    Integer.parseInt(quantity.getText().trim()),
                    String.valueOf(source.getSelectedItem()),
                    String.valueOf(destination.getSelectedItem())));
        } catch (NumberFormatException exception) {
            showError("Transfer quantity must be a whole number.");
            return Optional.empty();
        }
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Inventory Management System",
                JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmProductDeletion(String name) {
        return JOptionPane.showConfirmDialog(this, "Delete product \"" + name + "\"?",
                "Confirm product deletion", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public int getSelectedProductId() { return inventoryView.getSelectedId(); }
    public int getSelectedCategoryId() { return categoriesView.getSelectedId(); }
    public int getSelectedTransferId() { return transfersView.getSelectedId(); }
    public int getDisplayedTransferIndex() { return transfersView.getDisplayedIndex(); }

    private static JPanel form(Object... labelAndFields) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < labelAndFields.length; i += 2) {
            panel.add(new JLabel((String) labelAndFields[i]));
            panel.add((java.awt.Component) labelAndFields[i + 1]);
        }
        panel.setPreferredSize(new Dimension(440, Math.max(100, (labelAndFields.length / 2) * 34)));
        return panel;
    }

    public static final class ProductInput {
        private final String modelNo, name, brand, category, subcategory;
        private final double mrp, wholesalePrice;
        private final int stock, reorderThreshold;

        private ProductInput(
                String modelNo, String name, String brand, String category, String subcategory,
                double mrp, double wholesalePrice, int stock, int reorderThreshold) {
            this.modelNo = modelNo;
            this.name = name;
            this.brand = brand;
            this.category = category;
            this.subcategory = subcategory;
            this.mrp = mrp;
            this.wholesalePrice = wholesalePrice;
            this.stock = stock;
            this.reorderThreshold = reorderThreshold;
        }

        public String getModelNo() { return modelNo; }
        public String getName() { return name; }
        public String getBrand() { return brand; }
        public String getCategory() { return category; }
        public String getSubcategory() { return subcategory; }
        public double getMrp() { return mrp; }
        public double getWholesalePrice() { return wholesalePrice; }
        public int getStock() { return stock; }
        public int getReorderThreshold() { return reorderThreshold; }
    }

    public static final class OrderInput {
        private final String customer;
        private final ArrayList<OrderLineInput> items;
        private OrderInput(String customer, ArrayList<OrderLineInput> items) {
            this.customer = customer;
            this.items = new ArrayList<>(items);
        }
        public String getCustomer() { return customer; }
        public ArrayList<OrderLineInput> getItems() { return new ArrayList<>(items); }
    }

    public static final class OrderLineInput {
        private final int productId, quantity;
        private OrderLineInput(int productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        public int getProductId() { return productId; }
        public int getQuantity() { return quantity; }
    }

    public static final class TransferInput {
        private final int productId, quantity;
        private final String source, destination;
        private TransferInput(int productId, int quantity, String source, String destination) {
            this.productId = productId; this.quantity = quantity;
            this.source = source; this.destination = destination;
        }
        public int getProductId() { return productId; }
        public int getQuantity() { return quantity; }
        public String getSource() { return source; }
        public String getDestination() { return destination; }
    }

    public static final class FilterInput {
        private final String category;
        private final String brand;
        private final boolean lowStockOnly;
        public FilterInput(String category, String brand, boolean lowStockOnly) {
            this.category = category;
            this.brand = brand;
            this.lowStockOnly = lowStockOnly;
        }
        public String getCategory() { return category; }
        public String getBrand() { return brand; }
        public boolean isLowStockOnly() { return lowStockOnly; }
    }
}
