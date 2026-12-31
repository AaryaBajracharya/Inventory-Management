package view;

import java.util.List;
import javax.swing.*;
import model.ProductModel;
import view.components.TablePage;
import view.theme.UiTheme;

/** The Inventory page: every product, with sort, search and filter controls. */
public final class InventoryView extends TablePage {
    /** What the user can do on this page. */
    public interface Actions {
        void addProduct();
        void editProduct(int id);
        void deleteProduct(int id);
        /** The ID is -1 if no product is selected. */
        void addStock(int id);
        void searchProducts(String query);
        void sortProducts(String field);
        void filterProducts(String brand, boolean lowStockOnly);
    }

    private final JTextField searchField;
    private final JTextField brandFilter = new JTextField(10);
    private final JCheckBox lowStockOnly = new JCheckBox("Low stock only");
    private final JComboBox<String> sortField =
            new JComboBox<>(new String[] {"Name", "Brand", "MRP", "Stock"});
    private Actions actions;

    InventoryView(Runnable openBrands) {
        super("ID", "Model No", "Name", "Brand",
                "MRP", "Cost price", "Cost before VAT", "Stock", "Reorder at");
        addPrimaryButton("+ Add product", () -> actions.addProduct());
        addButton("+ Add stock", () -> actions.addStock(getSelectedId()));
        addButton("Brands", openBrands);
        addButton("Edit", () -> withSelectedId(actions::editProduct));
        addButton("Delete", () -> withSelectedId(actions::deleteProduct));
        searchField = addSearch(query -> actions.searchProducts(query));
        searchField.setToolTipText(
                "Name, Model No, brand, price or date bought or sold (yyyy-mm-dd)");

        newToolbarRow();
        addControl(new JLabel("Sort by:"));
        addControl(sortField);
        addButton("Sort", () -> actions.sortProducts((String) sortField.getSelectedItem()));
        addControl(new JLabel("Brand:"));
        addControl(brandFilter);
        addControl(lowStockOnly);
        addButton("Apply filter", () ->
                actions.filterProducts(brandFilter.getText(), lowStockOnly.isSelected()));
    }

    public void setActions(Actions actions) {
        this.actions = actions;
    }

    public void display(List<ProductModel> products) {
        showRows(products, product -> new Object[] {
            product.getId(), product.getModelNo(), product.getName(), product.getBrand(),
            UiTheme.money(product.getMrp()),
            UiTheme.money(product.getCostPrice()),
            UiTheme.money(product.getCostPriceBeforeVat()),
            product.getStock(), product.getReorderThreshold()
        });
    }

    /** Clears any search or filter so the table lists every product. */
    void showAll() {
        brandFilter.setText("");
        lowStockOnly.setSelected(false);
        searchField.setText("");
        actions.searchProducts("");
    }

    /** Clears any search or brand filter and lists only the low-stock products. */
    void showLowStock() {
        brandFilter.setText("");
        lowStockOnly.setSelected(true);
        searchField.setText("");
        actions.filterProducts("", true);
    }
}
