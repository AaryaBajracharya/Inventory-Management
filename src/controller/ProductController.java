package controller;

import model.*;
import view.*;

/** Handles the Inventory page and the Add/Edit Product form. */
final class ProductController extends PageController implements InventoryView.Actions {
    private final BillController bills;

    ProductController(HomeView view, InventoryRepository repository,
            DashboardController dashboard, BillController bills) {
        super(view, repository, dashboard);
        this.bills = bills;
        view.getInventoryView().setActions(this);
        view.setAddProductFromPurchaseHandler(this::addProductFromPurchase);
        view.setProductSearch(repository::searchProducts);
    }

    @Override
    protected void refreshPage() {
        displayProducts();
    }

    @Override
    public void addProduct() {
        view.openProductForm(null, input -> attempt(() -> saveNew(input)));
    }

    /**
     * Adds a product without leaving the purchase bill being entered, then selects it there.
     * It starts at 0 stock; the bill supplies its stock.
     */
    private void addProductFromPurchase() {
        view.openProductForm(null, input -> attempt(() -> {
            ProductModel added = saveNew(input);
            view.selectPurchaseProduct(added.getId());
        }));
    }

    private ProductModel saveNew(ProductInput input) {
        ProductModel added = repository.addProduct(input);
        refresh();
        return added;
    }

    @Override
    public void editProduct(int id) {
        ProductModel product = findProduct(id);
        if (product != null) {
            view.openProductForm(product, input -> attempt(() -> saveChanges(id, input)));
        }
    }

    private void saveChanges(int id, ProductInput input) {
        if (!repository.updateProduct(id, input)) {
            throw new IllegalStateException("This product no longer exists.");
        }
        refresh();
    }

    @Override
    public void deleteProduct(int id) {
        ProductModel product = findProduct(id);
        if (product == null || !view.confirm("Confirm product deletion",
                "Delete product \"" + product.getName() + "\"?")) {
            return;
        }
        attempt(() -> {
            repository.deleteProduct(id);
            refresh();
        });
    }

    @Override
    public void addStock(int id) {
        bills.openForm(BillModel.Kind.PURCHASE, id);
    }

    @Override
    public void searchProducts(String query) {
        view.getInventoryView().display(repository.searchProducts(query));
    }

    @Override
    public void sortProducts(String field) {
        view.getInventoryView().display(repository.getProductsSorted(field, true));
    }

    @Override
    public void filterProducts(String brand, boolean lowStockOnly) {
        view.getInventoryView().display(repository.filterProducts(brand, lowStockOnly));
    }

    /** The product with this ID, or null (after telling the user) if it has gone. */
    private ProductModel findProduct(int id) {
        ProductModel product = repository.getProduct(id).orElse(null);
        if (product == null) {
            view.showError("The selected product no longer exists.");
            refresh();
        }
        return product;
    }
}
