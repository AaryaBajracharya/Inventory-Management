package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.StockTransferModel;

public final class TransfersView extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Product", "Qty", "Source", "Destination", "Created", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel transferDetails = new JLabel("No transfers yet");
    private int displayedIndex = -1;
    private Runnable addHandler;
    private IntConsumer completeHandler;
    private IntConsumer cancelHandler;
    private IntConsumer removeHandler;
    private Runnable previousHandler;
    private Runnable nextHandler;

    public TransfersView() {
        super(new BorderLayout(8, 8));
        setBackground(UiTheme.CANVAS);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setOpaque(false);
        JButton add = UiTheme.primaryButton("+ Create transfer");
        JButton complete = UiTheme.button("Complete");
        JButton cancel = UiTheme.button("Cancel");
        JButton remove = UiTheme.button("Remove");
        JButton previous = UiTheme.button("Previous");
        JButton next = UiTheme.button("Next");
        controls.add(add);
        controls.add(complete);
        controls.add(cancel);
        controls.add(remove);
        controls.add(previous);
        controls.add(next);
        add.addActionListener(event -> run(addHandler));
        complete.addActionListener(event -> withSelected(completeHandler));
        cancel.addActionListener(event -> withSelected(cancelHandler));
        remove.addActionListener(event -> withSelected(removeHandler));
        previous.addActionListener(event -> run(previousHandler));
        next.addActionListener(event -> run(nextHandler));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);

        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBackground(UiTheme.SURFACE);
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JLabel detailTitle = new JLabel("CURRENT TRANSFER");
        detailTitle.setFont(UiTheme.font(10f, java.awt.Font.BOLD));
        detailTitle.setForeground(UiTheme.MUTED);
        transferDetails.setFont(UiTheme.font(13f));
        transferDetails.setForeground(UiTheme.TEXT);
        detailPanel.add(detailTitle, BorderLayout.NORTH);
        detailPanel.add(transferDetails, BorderLayout.CENTER);
        JScrollPane tableScroll = new JScrollPane(table);
        UiTheme.styleScrollPane(tableScroll);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 24));
        add(controls, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(detailPanel, BorderLayout.SOUTH);
    }

    public void setHandlers(Runnable add, IntConsumer complete, IntConsumer cancel,
            IntConsumer remove, Runnable previous, Runnable next) {
        addHandler = add;
        completeHandler = complete;
        cancelHandler = cancel;
        removeHandler = remove;
        previousHandler = previous;
        nextHandler = next;
    }

    public void display(LinkedList<StockTransferModel> transfers, int currentIndex) {
        tableModel.setRowCount(0);
        for (StockTransferModel transfer : transfers) {
            tableModel.addRow(new Object[] {
                transfer.getId(), transfer.getProductName(), transfer.getQuantity(),
                transfer.getSource(), transfer.getDestination(),
                DATE_FORMAT.format(transfer.getCreatedAt()), transfer.getStatus()
            });
        }
        displayedIndex = currentIndex;
        if (currentIndex >= 0 && currentIndex < transfers.size()) {
            StockTransferModel transfer = transfers.get(currentIndex);
            table.setRowSelectionInterval(currentIndex, currentIndex);
            transferDetails.setText(String.format(
                    "#%d: %s (%d) from %s to %s — %s",
                    transfer.getId(), transfer.getProductName(), transfer.getQuantity(),
                    transfer.getSource(), transfer.getDestination(), transfer.getStatus()));
        } else {
            transferDetails.setText("No transfers yet");
        }
    }

    public int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        return (Integer) table.getValueAt(row, 0);
    }

    public int getDisplayedIndex() { return displayedIndex; }

    private void withSelected(IntConsumer action) {
        int id = getSelectedId();
        if (id >= 0 && action != null) action.accept(id);
    }

    private static void run(Runnable action) {
        if (action != null) action.run();
    }
}
