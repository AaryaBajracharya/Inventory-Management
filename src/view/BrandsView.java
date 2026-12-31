package view;

import java.awt.Dimension;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.JLabel;
import javax.swing.JTextField;
import model.BrandModel;
import model.ProductModel;
import view.components.TablePage;

/** The Brands sub-panel: every brand, with a box to add another and a button to delete one. */
public final class BrandsView extends TablePage {
    private final JTextField nameField = new JTextField(20);
    private Consumer<String> addHandler;
    private IntConsumer deleteHandler;

    BrandsView() {
        super("ID", "Brand", "Products");
        setPreferredSize(new Dimension(640, 440));
        nameField.addActionListener(event -> addBrand());
        addControl(new JLabel("Brand name:"));
        addControl(nameField);
        addPrimaryButton("+ Add brand", this::addBrand);
        addButton("Delete", () -> withSelectedId(deleteHandler));
    }

    /** The handler receives the name typed in the box. */
    public void setAddHandler(Consumer<String> addHandler) {
        this.addHandler = addHandler;
    }

    /** The handler receives the selected brand's ID. */
    public void setDeleteHandler(IntConsumer deleteHandler) {
        this.deleteHandler = deleteHandler;
    }

    void display(List<BrandModel> brands, List<ProductModel> products) {
        showRows(brands, brand -> new Object[] {
            brand.getId(), brand.getName(), countProducts(brand, products)
        });
    }

    void clearInput() {
        nameField.setText("");
    }

    private void addBrand() {
        addHandler.accept(nameField.getText());
    }

    private static long countProducts(BrandModel brand, List<ProductModel> products) {
        return products.stream()
                .filter(product -> product.getBrand().equalsIgnoreCase(brand.getName()))
                .count();
    }
}
