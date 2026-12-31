package controller;

import model.*;
import model.BillModel.Kind;
import view.*;

/** Handles the Purchase Bill and Sales Bill pages and their forms. */
final class BillController extends PageController {
    BillController(HomeView view, InventoryRepository repository, DashboardController dashboard) {
        super(view, repository, dashboard);
        for (Kind kind : Kind.values()) {
            view.getBillsView(kind).setActions(new BillsView.Actions() {
                @Override public void createBill() { openForm(kind, -1); }
                @Override public void deleteBill(String billNo) { delete(kind, billNo); }
                @Override public void searchBills(String query) { search(kind, query); }
            });
        }
    }

    @Override
    protected void refreshPage() {
        for (Kind kind : Kind.values()) {
            view.getBillsView(kind).display(repository.getBills(kind));
        }
        displayProducts();
    }

    /** Opens the bill form on the given product, or on the first one if the ID is -1. */
    void openForm(Kind kind, int productId) {
        if (kind == Kind.SALE && repository.getProducts().isEmpty()) {
            view.showError("Add a product before recording a sales bill.");
            return;
        }
        view.openBillForm(kind, productId, input -> attempt(() -> save(kind, input)));
    }

    private void save(Kind kind, BillInput input) {
        repository.recordBill(kind, input.billNo, input.productId,
                input.quantity, input.unitPrice, input.party, input.panNo, input.hsCode);
        refresh();
    }

    private void delete(Kind kind, String billNo) {
        boolean purchase = kind == Kind.PURCHASE;
        String name = describe(kind, billNo);
        if (!view.confirm("Confirm " + kind.getLabel().toLowerCase() + " deletion",
                "Delete " + name + "? Its quantity will be "
                + (purchase ? "removed from" : "returned to") + " stock.")) {
            return;
        }
        attempt(() -> {
            repository.deleteBill(kind, billNo);
            refresh();
        });
    }

    private void search(Kind kind, String query) {
        view.getBillsView(kind).display(repository.searchBills(kind, query));
    }

    /** For example "purchase bill B-12". */
    private static String describe(Kind kind, String billNo) {
        return kind.getLabel().toLowerCase() + " bill " + billNo;
    }
}
