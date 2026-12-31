package view;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.JButton;
import javax.swing.JTextField;
import model.BillModel.Kind;
import model.ProductModel;
import view.components.FormPage;
import view.components.ProductComboBox;
import view.theme.UiTheme;

/** The sub-panel for entering a purchase bill (which adds stock) or a sales bill. */
final class BillFormView extends FormPage<BillInput> {
    private final Kind kind;
    private final JTextField billNo;
    private final ProductComboBox product = new ProductComboBox();
    private final JTextField hsCode;
    private final JTextField quantity;
    private final JTextField price;
    private final JTextField party;
    private final JTextField panNo;

    /** The product the price was last filled in for, so a typed price is not overwritten. */
    private int pricedProductId = -1;
    private boolean reloading;

    /** {@code addProduct} opens the Add Product panel; null leaves its button out. */
    BillFormView(Kind kind, Runnable close, Runnable addProduct) {
        super("Save " + kind.getBillName(), close);
        this.kind = kind;

        billNo = addTextField("Bill No");
        if (addProduct == null) {
            addField("Product", product);
        } else {
            JButton addButton = UiTheme.button("+ New product", addProduct);
            addButton.setToolTipText("Add a product that is not in the inventory yet");
            addField("Product", product, addButton);
        }
        hsCode = addTextField("HS code");
        quantity = addTextField("Quantity");
        price = addTextField(kind.getPriceLabel());
        party = addTextField(kind.getPartyLabel());
        panNo = addTextField("PAN No");
        product.addActionListener(event -> updatePrice());
    }

    /** Starts the form afresh, on the given product if its ID is in the list. */
    void start(int productId, Predicate<BillInput> saveHandler) {
        setSaveHandler(saveHandler);
        for (JTextField field : new JTextField[] {billNo, hsCode, price, party, panNo}) {
            field.setText("");
        }
        quantity.setText("1");
        pricedProductId = -1;
        product.selectFirst();
        product.selectProduct(productId);
        updatePrice();
    }

    /** Refreshes the product list, keeping the current choice where it still exists. */
    void setProducts(List<ProductModel> products) {
        reloading = true;
        product.setProducts(products);
        reloading = false;
        updatePrice();
    }

    /** Sets how the text typed in the product box is searched for. */
    void setProductSearch(Function<String, List<ProductModel>> search) {
        product.setSearch(search);
    }

    void selectProduct(int id) {
        product.selectProduct(id);
    }

    @Override
    protected BillInput readInput() {
        ProductModel selected = product.getProduct();
        if (selected == null) {
            throw new IllegalArgumentException("Choose a product from the list, or add one first.");
        }
        try {
            return new BillInput(billNo.getText(), selected.getId(),
                    wholeNumber(quantity), decimal(price),
                    party.getText(), panNo.getText(), hsCode.getText());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Quantity must be a whole number and "
                    + kind.getPriceLabel().toLowerCase() + " must be a number.");
        }
    }

    /** Fills in the usual price when a different product is chosen. */
    private void updatePrice() {
        ProductModel selected = product.getProduct();
        if (reloading || selected == null || selected.getId() == pricedProductId) {
            return;
        }
        pricedProductId = selected.getId();
        price.setText(Double.toString(
                kind == Kind.PURCHASE ? selected.getCostPrice() : selected.getMrp()));
    }
}
