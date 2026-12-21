package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.OrderModel;

public final class OrdersView extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DefaultTableModel pendingModel =
            tableModel("Order", "Customer", "Product / Qty", "Submitted", "Status");
    private final DefaultTableModel processedModel =
            tableModel("Order", "Customer", "Product / Qty", "Submitted", "Status");
    private final JTable pendingTable = new JTable(pendingModel);
    private final JLabel nextOrderLabel = new JLabel("No pending orders");
    private Runnable addHandler;
    private Runnable processHandler;
    private Runnable peekHandler;

    public OrdersView() {
        super(new BorderLayout(8, 8));
        setBackground(UiTheme.CANVAS);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setOpaque(false);
        JButton add = UiTheme.primaryButton("+ Enqueue order");
        JButton process = UiTheme.button("Process next");
        JButton peek = UiTheme.button("Peek next");
        controls.add(add);
        controls.add(process);
        controls.add(peek);
        controls.add(nextOrderLabel);
        add.addActionListener(event -> run(addHandler));
        process.addActionListener(event -> run(processHandler));
        peek.addActionListener(event -> run(peekHandler));

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 8));
        tables.setOpaque(false);
        JPanel pendingPanel = new JPanel(new BorderLayout());
        pendingPanel.setBackground(UiTheme.SURFACE);
        pendingPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        pendingPanel.add(sectionTitle("Pending queue — Front to rear"), BorderLayout.NORTH);
        UiTheme.styleTable(pendingTable);
        JScrollPane pendingScroll = new JScrollPane(pendingTable);
        UiTheme.styleScrollPane(pendingScroll);
        pendingPanel.add(pendingScroll, BorderLayout.CENTER);
        JPanel processedPanel = new JPanel(new BorderLayout());
        processedPanel.setBackground(UiTheme.SURFACE);
        processedPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        processedPanel.add(sectionTitle("Processed orders"), BorderLayout.NORTH);
        JTable processedTable = new JTable(processedModel);
        UiTheme.styleTable(processedTable);
        JScrollPane processedScroll = new JScrollPane(processedTable);
        UiTheme.styleScrollPane(processedScroll);
        processedPanel.add(processedScroll, BorderLayout.CENTER);
        tables.add(pendingPanel);
        tables.add(processedPanel);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));
        add(controls, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
    }

    public void setHandlers(Runnable add, Runnable process, Runnable peek) {
        addHandler = add;
        processHandler = process;
        peekHandler = peek;
    }

    public void display(ArrayList<OrderModel> pending, ArrayList<OrderModel> processed) {
        pendingModel.setRowCount(0);
        processedModel.setRowCount(0);
        for (OrderModel order : pending) pendingModel.addRow(orderRow(order));
        for (OrderModel order : processed) processedModel.addRow(orderRow(order));
        nextOrderLabel.setText(pending.isEmpty()
                ? "No pending orders" : "Next: #" + pending.get(0).getId());
    }

    private Object[] orderRow(OrderModel order) {
        StringBuilder items = new StringBuilder();
        for (model.OrderItemModel item : order.getItems()) {
            if (items.length() > 0) items.append(", ");
            items.append(item.getProductName()).append(" x").append(item.getQuantity());
        }
        return new Object[] {
            order.getId(), order.getCustomer(), items.toString(),
            DATE_FORMAT.format(order.getSubmittedAt()), order.getStatus()
        };
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static void run(Runnable action) {
        if (action != null) action.run();
    }

    private static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(14f, java.awt.Font.BOLD));
        label.setForeground(UiTheme.TEXT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 4, 10, 4));
        return label;
    }
}
