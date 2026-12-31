package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import model.BillModel;
import view.components.TablePage;
import view.theme.UiTheme;

/** The Overview page: the key figures on grey tiles, with the latest bills below them. */
public final class DashboardView extends JPanel {
    private final JLabel totalStock;
    private final JLabel productCount;
    private final JLabel lowStockCount;
    private final JLabel sales;
    private final JLabel purchases;
    private final RecentBillsTable recentBills = new RecentBillsTable();

    DashboardView(Runnable openAllStock, Runnable openLowStock) {
        super(new BorderLayout(0, 28));
        setBorder(UiTheme.padding(24, 24, 24, 24));

        JPanel stock = new JPanel(new GridLayout(1, 0, 16, 0));
        totalStock = addFigure(stock, "Total stock", createLinkTile(openAllStock));
        productCount = addFigure(stock, "Products", new JPanel(new BorderLayout()));
        lowStockCount = addFigure(stock, "Low stock", createLinkTile(openLowStock));

        JPanel money = new JPanel(new GridLayout(1, 0, 16, 0));
        sales = addFigure(money, "Sales", new JPanel(new BorderLayout()));
        purchases = addFigure(money, "Purchases", new JPanel(new BorderLayout()));

        JPanel groups = new JPanel(new BorderLayout(0, 28));
        groups.add(createGroup("Stock", stock), BorderLayout.NORTH);
        groups.add(createGroup("Money", money), BorderLayout.CENTER);
        add(groups, BorderLayout.NORTH);
        add(createGroup("Recent bills", recentBills), BorderLayout.CENTER);
    }

    public void displayFigures(long stockUnits, int products, int lowStock,
            double salesTotal, double purchasesTotal) {
        totalStock.setText(String.format("%,d", stockUnits));
        productCount.setText(Integer.toString(products));
        lowStockCount.setText(Integer.toString(lowStock));
        sales.setText(String.format("%,.2f", salesTotal));
        purchases.setText(String.format("%,.2f", purchasesTotal));
    }

    public void displayRecentBills(List<BillModel> bills) {
        recentBills.display(bills);
    }

    /** A row of tiles, or a table, with a heading above it. */
    private static JPanel createGroup(String heading, JPanel content) {
        JPanel group = new JPanel(new BorderLayout(0, 12));
        group.add(UiTheme.label(heading, UiTheme.bold(15), UiTheme.TEXT), BorderLayout.NORTH);
        group.add(content, BorderLayout.CENTER);
        return group;
    }

    /** A tile that opens a page: it has an arrow in its caption, and darkens under the mouse. */
    private static JButton createLinkTile(Runnable onClick) {
        JButton tile = UiTheme.button("", onClick);
        tile.setLayout(new BorderLayout());
        tile.getModel().addChangeListener(event -> tile.setBackground(
                tile.getModel().isRollover() ? UiTheme.TILE_HOVER : UiTheme.TILE));
        return tile;
    }

    /** Puts a caption and a large number on a tile, and returns the number's label. */
    private static JLabel addFigure(JPanel row, String caption, JComponent tile) {
        JLabel number = UiTheme.label("0", UiTheme.bold(28), UiTheme.TEXT);
        tile.setBackground(UiTheme.TILE);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                UiTheme.padding(18, 16, 18, 16)));
        tile.getAccessibleContext().setAccessibleName(caption);
        String text = tile instanceof JButton ? caption + " \u2192" : caption;
        tile.add(UiTheme.label(text, UiTheme.font(13), UiTheme.MUTED), BorderLayout.NORTH);
        tile.add(number, BorderLayout.CENTER);
        row.add(tile);
        return number;
    }

    /** The latest purchase and sales bills, newest first. */
    private static final class RecentBillsTable extends TablePage {
        RecentBillsTable() {
            super("Bill No", "Type", "Product", "Qty", "Total", "Supplier / Customer", "Date");
            hideToolbar();
            setBorder(null);
        }

        void display(List<BillModel> bills) {
            showRows(bills, bill -> new Object[] {
                bill.getBillNo(), bill.getKind().getLabel(), bill.getProductName(),
                bill.getQuantity(), UiTheme.money(bill.getTotal()), bill.getParty(),
                UiTheme.dateTime(bill.getDate())
            });
        }
    }
}
