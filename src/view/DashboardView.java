package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.LinkedList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import model.ProductModel;
import model.StockTransferModel;

public final class DashboardView extends JPanel {
    private final JLabel totalStock = new JLabel("0");
    private final JLabel credit = new JLabel("0.00");
    private final JLabel debit = new JLabel("0.00");
    private final JLabel profit = new JLabel("0.00");
    private final JLabel productCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel pendingCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lowStockCount = new JLabel("0", SwingConstants.CENTER);
    private final JLabel transferCount = new JLabel("0", SwingConstants.CENTER);
    private final JTextArea actionHistory = new JTextArea(8, 24);
    private final JTextArea dashboardDetails = new JTextArea(10, 50);
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");
    private Runnable undoHandler;
    private Runnable redoHandler;
    private Runnable openStockHandler;

    public DashboardView() {
        super(new BorderLayout(12, 12));
        setBackground(UiTheme.CANVAS);
        JPanel metrics = new JPanel(new GridLayout(2, 4, 12, 12));
        metrics.setOpaque(false);
        metrics.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        metrics.add(stockButton());
        metrics.add(metric("Credit (sales)", credit));
        metrics.add(metric("Debit (cost)", debit));
        metrics.add(metric("Profit", profit));
        for (JLabel amount : new JLabel[] {credit, debit, profit}) {
            amount.setFont(UiTheme.font(20f, Font.BOLD));
        }
        credit.setForeground(UiTheme.GREEN);
        debit.setForeground(UiTheme.RED);
        metrics.add(metric("Products", productCount));
        metrics.add(metric("Pending orders", pendingCount));
        metrics.add(metric("Low stock", lowStockCount));
        metrics.add(metric("Transfers", transferCount));

        actionHistory.setEditable(false);
        actionHistory.setFont(UiTheme.font(12f));
        actionHistory.setForeground(UiTheme.TEXT);
        actionHistory.setBackground(UiTheme.SURFACE);
        actionHistory.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        dashboardDetails.setEditable(false);
        dashboardDetails.setFont(UiTheme.font(13f));
        dashboardDetails.setForeground(UiTheme.TEXT);
        dashboardDetails.setBackground(UiTheme.SURFACE);
        dashboardDetails.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(UiTheme.SURFACE);
        historyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel historyTitle = UiTheme.title("Recent activity");
        historyTitle.setFont(UiTheme.font(15f, Font.BOLD));
        historyPanel.add(historyTitle, BorderLayout.NORTH);
        JScrollPane historyScroll = new JScrollPane(actionHistory);
        UiTheme.styleScrollPane(historyScroll);
        historyPanel.add(historyScroll, BorderLayout.CENTER);
        JPanel undoRedo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        undoRedo.setOpaque(false);
        styleAction(undoButton);
        styleAction(redoButton);
        undoButton.addActionListener(event -> run(undoHandler));
        redoButton.addActionListener(event -> run(redoHandler));
        undoRedo.add(undoButton);
        undoRedo.add(redoButton);
        historyPanel.add(undoRedo, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(metrics, BorderLayout.NORTH);
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);
        JPanel detailsPanel = UiTheme.card();
        detailsPanel.setLayout(new BorderLayout());
        JLabel detailsTitle = UiTheme.title("Attention needed");
        detailsTitle.setFont(UiTheme.font(15f, Font.BOLD));
        detailsPanel.add(detailsTitle, BorderLayout.NORTH);
        JScrollPane detailsScroll = new JScrollPane(dashboardDetails);
        UiTheme.styleScrollPane(detailsScroll);
        detailsPanel.add(detailsScroll, BorderLayout.CENTER);
        center.add(detailsPanel);
        center.add(historyPanel);
        add(center, BorderLayout.CENTER);
    }

    public void setHandlers(Runnable undo, Runnable redo) {
        undoHandler = undo;
        redoHandler = redo;
    }

    public void setOpenStockHandler(Runnable openStock) {
        openStockHandler = openStock;
    }

    public void displayTotals(long stockUnits, double totalCredit, double totalDebit) {
        double totalProfit = totalCredit - totalDebit;
        totalStock.setText(String.format("%,d", stockUnits));
        credit.setText(String.format("%,.2f", totalCredit));
        debit.setText(String.format("%,.2f", totalDebit));
        profit.setText(String.format("%,.2f", totalProfit));
        profit.setForeground(totalProfit < 0 ? UiTheme.RED : UiTheme.GREEN);
    }

    public void display(int totalProducts, int pendingOrders, int lowStock, int transfers,
            ArrayList<ProductModel> lowStockProducts,
            LinkedList<StockTransferModel> recentTransfers) {
        productCount.setText(Integer.toString(totalProducts));
        pendingCount.setText(Integer.toString(pendingOrders));
        lowStockCount.setText(Integer.toString(lowStock));
        transferCount.setText(Integer.toString(transfers));
        StringBuilder details = new StringBuilder("LOW STOCK\n");
        if (lowStockProducts.isEmpty()) {
            details.append("No low-stock products.\n");
        } else {
            for (ProductModel product : lowStockProducts) {
                details.append(product.getModelNo()).append(" — ")
                        .append(product.getName()).append(" (")
                        .append(product.getStock()).append(" left; reorder at ")
                        .append(product.getReorderThreshold()).append(")\n");
            }
        }
        details.append("\nRECENT TRANSFERS\n");
        int first = Math.max(0, recentTransfers.size() - 5);
        for (int i = recentTransfers.size() - 1; i >= first; i--) {
            StockTransferModel transfer = recentTransfers.get(i);
            details.append("#").append(transfer.getId()).append(" ")
                    .append(transfer.getProductName()).append(" x")
                    .append(transfer.getQuantity()).append(" ")
                    .append(transfer.getSource()).append(" → ")
                    .append(transfer.getDestination()).append(" (")
                    .append(transfer.getStatus()).append(")\n");
        }
        dashboardDetails.setText(details.toString());
    }

    public void displayActionHistory(ArrayList<String> entries, boolean canUndo, boolean canRedo) {
        actionHistory.setText(String.join(System.lineSeparator(), entries));
        undoButton.setEnabled(canUndo);
        redoButton.setEnabled(canRedo);
    }

    private JPanel metric(String title, JLabel value) {
        JPanel card = new JPanel();
        fillCard(card, title, value);
        return card;
    }

    private JButton stockButton() {
        JButton card = new JButton();
        fillCard(card, "Total stock", totalStock);
        JLabel link = new JLabel("View all \u2192");
        link.setFont(UiTheme.font(12f, Font.BOLD));
        link.setForeground(UiTheme.PRIMARY);
        card.add(link, BorderLayout.EAST);
        card.setContentAreaFilled(false);
        card.setOpaque(true);
        card.setFocusPainted(false);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Open the stock tab");
        card.getAccessibleContext().setAccessibleName("Total stock, view all");
        Runnable updateBorder = () -> card.setBorder(cardBorder(
                card.getModel().isRollover() || card.isFocusOwner()
                        ? UiTheme.PRIMARY : UiTheme.BORDER));
        card.addChangeListener(event -> updateBorder.run());
        card.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) { updateBorder.run(); }
            @Override
            public void focusLost(java.awt.event.FocusEvent event) { updateBorder.run(); }
        });
        card.addActionListener(event -> run(openStockHandler));
        return card;
    }

    private static Border cardBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(12, 16, 10, 16));
    }

    private static void fillCard(JComponent card, String title, JLabel value) {
        card.setLayout(new BorderLayout(4, 4));
        card.setBackground(UiTheme.SURFACE);
        card.setBorder(cardBorder(UiTheme.BORDER));
        JLabel label = new JLabel(title);
        label.setFont(UiTheme.font(12f, Font.BOLD));
        label.setForeground(UiTheme.MUTED);
        card.add(label, BorderLayout.NORTH);
        value.setHorizontalAlignment(SwingConstants.LEFT);
        value.setFont(UiTheme.font(24f, Font.BOLD));
        value.setForeground(UiTheme.TEXT);
        card.add(value, BorderLayout.CENTER);
    }

    private static JButton styleAction(JButton button) {
        button.setFont(UiTheme.font(12f, Font.BOLD));
        button.setForeground(UiTheme.TEXT);
        button.setBackground(UiTheme.SURFACE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(7, 11, 7, 11)));
        button.setFocusPainted(false);
        return button;
    }

    private static void run(Runnable action) {
        if (action != null) action.run();
    }
}
