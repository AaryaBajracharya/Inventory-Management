package view.components;

import java.awt.Component;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.plaf.metal.MetalComboBoxEditor;
import model.ProductModel;
import view.theme.UiTheme;

/**
 * A product list that can be searched by typing in it. Typing clears the choice until a product
 * is picked from the matches, so the box never holds a product other than the one it shows.
 */
public final class ProductComboBox extends JComboBox<ProductModel> {
    private final ProductList list = new ProductList();
    private final SearchEditor searchEditor = new SearchEditor();
    private List<ProductModel> products = new ArrayList<>();
    private Function<String, List<ProductModel>> search = query -> products;

    /** True while typed text is being searched for, when the text must be left alone. */
    private boolean searching;

    public ProductComboBox() {
        setModel(list);
        setEditor(searchEditor);
        setEditable(true);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(
                        list, describe((ProductModel) value), index, selected, focused);
                setBorder(UiTheme.padding(4, 10, 4, 10));
                return this;
            }
        });
        addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent event) {
                if (getProduct() != null) {
                    list.show(products); // Nothing is being searched for, so offer everything.
                }
            }
            @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent event) {}
            @Override public void popupMenuCanceled(PopupMenuEvent event) {}
        });
    }

    private static String describe(ProductModel product) {
        return product == null ? "" : String.format("%s \u2014 %s (stock %d)",
                product.getModelNo(), product.getName(), product.getStock());
    }

    /** Sets how the typed text is searched for. */
    public void setSearch(Function<String, List<ProductModel>> search) {
        this.search = search;
    }

    /** The chosen product, or null if there is none. */
    public ProductModel getProduct() {
        return (ProductModel) getSelectedItem();
    }

    /** Replaces the list, keeping the current choice where it still exists. */
    public void setProducts(List<ProductModel> products) {
        ProductModel selected = getProduct();
        this.products = products;
        list.show(products);
        setSelectedItem(selected == null ? null : findProduct(selected.getId()));
    }

    /** Selects a product by ID; does nothing if it is not in the list. */
    public void selectProduct(int id) {
        ProductModel product = findProduct(id);
        if (product != null) {
            setSelectedItem(product);
        }
    }

    public void selectFirst() {
        setSelectedItem(products.isEmpty() ? null : products.get(0));
    }

    private ProductModel findProduct(int id) {
        for (ProductModel product : products) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    /** Lists the products matching the typed text. */
    private void searchTypedText() {
        searching = true;
        list.setSelectedItem(null);
        list.show(search.apply(searchEditor.getText()));
        searching = false;
        setPopupVisible(false); // Reopening it fits its height to the new matches.
        if (isShowing() && list.getSize() > 0) {
            setPopupVisible(true);
        }
    }

    private boolean isSearchUnfinished() {
        return getProduct() == null && !searchEditor.getText().trim().isEmpty();
    }

    /** The products on offer, and the chosen one, which need not be among them. */
    private static final class ProductList extends AbstractListModel<ProductModel>
            implements ComboBoxModel<ProductModel> {
        private List<ProductModel> shown = new ArrayList<>();
        private Object selected;

        void show(List<ProductModel> products) {
            shown = products;
            fireContentsChanged(this, 0, Math.max(0, shown.size() - 1));
        }

        @Override public int getSize() { return shown.size(); }

        @Override
        public ProductModel getElementAt(int index) {
            return index >= 0 && index < shown.size() ? shown.get(index) : null;
        }

        @Override public Object getSelectedItem() { return selected; }

        @Override
        public void setSelectedItem(Object product) {
            selected = product;
            fireContentsChanged(this, -1, -1);
        }
    }

    /** The text box: it shows the chosen product, and searches when the user types in it. */
    private final class SearchEditor extends MetalComboBoxEditor {
        private boolean settingText;

        SearchEditor() {
            editor.setBorder(BorderFactory.createCompoundBorder(
                    editor.getBorder(), UiTheme.padding(0, 8, 0, 0)));
            editor.setToolTipText(
                    "Type a name, Model No, brand, price or date bought or sold (yyyy-mm-dd)");
            editor.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent event) { textChanged(); }
                @Override public void removeUpdate(DocumentEvent event) { textChanged(); }
                @Override public void changedUpdate(DocumentEvent event) {}
            });
            editor.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent event) {
                    // Enter picks the best match rather than saving the form.
                    if (event.getKeyCode() == KeyEvent.VK_ENTER && isSearchUnfinished()) {
                        event.consume();
                        if (list.getSize() > 0) {
                            ProductComboBox.this.setSelectedItem(list.getElementAt(0));
                            setPopupVisible(false);
                        }
                    }
                }
            });
            editor.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent event) {
                    // Selects everything, so typing starts a new search.
                    editor.setCaretPosition(editor.getText().length());
                    editor.moveCaretPosition(0);
                }
            });
        }

        String getText() { return editor.getText(); }

        private void textChanged() {
            if (!settingText) {
                // Later, because one keystroke over selected text makes two changes.
                SwingUtilities.invokeLater(() -> {
                    if (!editor.getText().equals(describe(getProduct()))) {
                        searchTypedText();
                    }
                });
            }
        }

        @Override
        public void setItem(Object product) {
            if (searching) {
                return;
            }
            settingText = true;
            editor.setText(describe((ProductModel) product));
            editor.setCaretPosition(0);
            settingText = false;
        }

        @Override public Object getItem() { return getProduct(); }
    }
}
