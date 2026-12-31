package view;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JLabel;
import model.BillModel;
import model.BillModel.Kind;
import view.components.TablePage;
import view.theme.UiTheme;

/** The Purchase Bill or Sales Bill page: a table of bills with their totals below. */
public final class BillsView extends TablePage {
    /** What the user can do on this page. */
    public interface Actions {
        void createBill();
        void deleteBill(String billNo);
        void searchBills(String query);
    }

    private final JLabel summary = UiTheme.label(" ", UiTheme.font(13), UiTheme.MUTED);
    private Actions actions;

    BillsView(Kind kind) {
        super("Bill No", "Date", "Model No", "Product", "HS code", "Qty",
                kind.getPriceLabel(), "Total", kind.getPartyLabel(), "PAN No");
        addPrimaryButton("+ Create " + kind.getBillName(), () -> actions.createBill());
        addButton("Delete", this::deleteSelected);
        addSearch(query -> actions.searchBills(query));
        add(summary, BorderLayout.SOUTH);
    }

    public void setActions(Actions actions) {
        this.actions = actions;
    }

    public void display(List<BillModel> bills) {
        showRows(bills, bill -> new Object[] {
            bill.getBillNo(), UiTheme.dateTime(bill.getDate()), bill.getModelNo(),
            bill.getProductName(), bill.getHsCode(), bill.getQuantity(),
            UiTheme.money(bill.getUnitPrice()), UiTheme.money(bill.getTotal()),
            bill.getParty(), bill.getPanNo()
        });
        int units = 0;
        double total = 0;
        for (BillModel bill : bills) {
            units += bill.getQuantity();
            total += bill.getTotal();
        }
        summary.setText(String.format("%d bill%s   |   %d units   |   Total %.2f",
                bills.size(), bills.size() == 1 ? "" : "s", units, total));
    }

    private void deleteSelected() {
        Object billNo = getSelectedKey();
        if (billNo != null) {
            actions.deleteBill((String) billNo);
        }
    }
}
