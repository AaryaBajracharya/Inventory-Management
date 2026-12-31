package view;

import java.util.List;
import java.util.function.Predicate;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.BrandModel;
import model.ProductInput;
import model.ProductModel;
import view.components.FormPage;
import view.theme.UiTheme;

/** The Add Product / Edit Product sub-panel. */
final class ProductFormView extends FormPage<ProductInput> {
    private final JTextField modelNo;
    private final JTextField name;
    private final JComboBox<String> brand = new JComboBox<>();
    private final JTextField mrp;
    private final JTextField costPrice;
    private final JTextField costBeforeVat;
    private final JLabel stock = new JLabel();
    private final JTextField reorderThreshold;
    private String title = "Add Product";

    ProductFormView(Runnable close, Runnable openBrands) {
        super("Save product", close);
        stock.setForeground(UiTheme.MUTED);

        modelNo = addTextField("Model No");
        name = addTextField("Product name");
        addField("Brand", brand, UiTheme.button("+ New brand", openBrands));
        mrp = addTextField("MRP");
        costPrice = addTextField("Cost price");
        costBeforeVat = addTextField("Cost price before VAT ("
                + Math.round(ProductModel.VAT_RATE * 100) + "% VAT)");
        addField("Stock", stock);
        reorderThreshold = addTextField("Reorder threshold");

        costBeforeVat.setEditable(false);
        costPrice.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { updateCostBeforeVat(); }
            @Override public void removeUpdate(DocumentEvent event) { updateCostBeforeVat(); }
            @Override public void changedUpdate(DocumentEvent event) { updateCostBeforeVat(); }
        });
    }

    String getTitle() { return title; }

    /** Starts the form empty, or filled in from {@code product} if one is given. */
    void start(ProductModel product, Predicate<ProductInput> saveHandler) {
        setSaveHandler(saveHandler);
        if (product == null) {
            startEmpty();
        } else {
            startFrom(product);
        }
    }

    private void startEmpty() {
        title = "Add Product";
        for (JTextField field : new JTextField[] {
            modelNo, name, mrp, costPrice, reorderThreshold
        }) {
            field.setText("");
        }
        if (brand.getItemCount() > 0) {
            brand.setSelectedIndex(0);
        }
        showStock(0);
    }

    private void startFrom(ProductModel product) {
        title = "Edit Product";
        modelNo.setText(product.getModelNo());
        name.setText(product.getName());
        selectBrand(product.getBrand());
        mrp.setText(Double.toString(product.getMrp()));
        costPrice.setText(Double.toString(product.getCostPrice()));
        reorderThreshold.setText(Integer.toString(product.getReorderThreshold()));
        showStock(product.getStock());
    }

    /** Refreshes the brand list, keeping the current choice where it still exists. */
    void setBrands(List<BrandModel> brands) {
        Object selected = brand.getSelectedItem();
        brand.removeAllItems();
        for (BrandModel item : brands) {
            brand.addItem(item.getName());
        }
        if (selected != null) {
            brand.setSelectedItem(selected);
        }
    }

    void selectBrand(String brandName) {
        brand.setSelectedItem(brandName);
    }

    @Override
    protected ProductInput readInput() {
        if (brand.getSelectedItem() == null) {
            throw new IllegalArgumentException("Add a brand first with \"+ New brand\".");
        }
        try {
            return new ProductInput(modelNo.getText(), name.getText(),
                    (String) brand.getSelectedItem(),
                    decimal(mrp), decimal(costPrice), wholeNumber(reorderThreshold));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("MRP and cost price must be numbers; "
                    + "reorder threshold must be a whole number.");
        }
    }

    private void showStock(int units) {
        stock.setText(units + "  (add stock through Purchase Bill)");
    }

    private void updateCostBeforeVat() {
        try {
            costBeforeVat.setText(UiTheme.money(ProductModel.costBeforeVat(decimal(costPrice))));
        } catch (NumberFormatException exception) {
            costBeforeVat.setText("");
        }
    }
}
