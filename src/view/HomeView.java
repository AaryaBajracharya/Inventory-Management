package view;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.*;
import model.BillModel.Kind;
import model.BrandModel;
import model.NavigationStack;
import model.NotificationModel;
import model.ProductInput;
import model.ProductModel;
import view.components.Dialogs;
import view.components.FormPage;
import view.components.HeaderBar;
import view.components.NotificationActions;
import view.components.NotificationButton;
import view.components.PanelOverlay;

/**
 * The main window. It switches between the main pages, and opens sub-panels (the forms and
 * Brands) on top of them over a darkened background. Each page's controller gets the page
 * it needs from here and then talks to it directly.
 */
public final class HomeView extends JFrame {
    private Runnable addProductFromPurchase;

    private final NavigationStack<Page> navigation = new NavigationStack<>();
    private Page section = Page.DASHBOARD;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageArea = new JPanel(pageLayout);
    private final Map<Page, JPanel> subPanels = new EnumMap<>(Page.class);

    private final DashboardView dashboardView =
            new DashboardView(this::openAllStock, this::openLowStock);
    private final InventoryView inventoryView = new InventoryView(() -> openPanel(Page.BRANDS));
    private final BrandsView brandsView = new BrandsView();
    private final BillsView purchasesView = new BillsView(Kind.PURCHASE);
    private final BillsView salesView = new BillsView(Kind.SALE);
    private final ProductFormView productForm =
            new ProductFormView(this::goBack, () -> openPanel(Page.BRANDS));
    private final BillFormView purchaseForm =
            new BillFormView(Kind.PURCHASE, this::goBack, () -> addProductFromPurchase.run());
    private final BillFormView saleForm = new BillFormView(Kind.SALE, this::goBack, null);

    private final NotificationButton notificationButton = new NotificationButton(getLayeredPane());
    private final HeaderBar header = new HeaderBar(notificationButton);
    private final Sidebar sidebar = new Sidebar(this::openSection);
    private final PanelOverlay overlay = new PanelOverlay(getLayeredPane(), this::goBack);

    public HomeView() {
        setTitle("Tickmark IMS | Inventory Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        pageArea.add(dashboardView, Page.DASHBOARD.name());
        pageArea.add(inventoryView, Page.INVENTORY.name());
        pageArea.add(purchasesView, Page.PURCHASES.name());
        pageArea.add(salesView, Page.SALES.name());

        subPanels.put(Page.PRODUCT_FORM, productForm);
        subPanels.put(Page.BRANDS, brandsView);
        subPanels.put(Page.PURCHASE_FORM, purchaseForm);
        subPanels.put(Page.SALE_FORM, saleForm);

        JPanel main = new JPanel(new BorderLayout());
        main.add(header, BorderLayout.NORTH);
        main.add(pageArea, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);

        getRootPane().registerKeyboardAction(event -> goBack(),
                KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        openSection(section);
    }

    // ----- Pages, for their controllers -----

    public DashboardView getDashboardView() { return dashboardView; }
    public InventoryView getInventoryView() { return inventoryView; }
    public BrandsView getBrandsView() { return brandsView; }

    public BillsView getBillsView(Kind kind) {
        return kind == Kind.PURCHASE ? purchasesView : salesView;
    }

    private BillFormView getBillForm(Kind kind) {
        return kind == Kind.PURCHASE ? purchaseForm : saleForm;
    }

    // ----- Navigation -----

    /** Shows a main page. These replace each other, so they never go on the stack. */
    private void openSection(Page page) {
        section = page;
        pageLayout.show(pageArea, page.name());
        sidebar.select(page);
        header.setTitle(page.getTitle());
    }

    /** Opens a sub-panel on top of whatever is showing, by pushing it onto the stack. */
    private void openPanel(Page panel) {
        navigation.push(panel);
        showTopPanel();
    }

    /** Pops the top sub-panel, uncovering the one below or, after the last, the main page. */
    private void goBack() {
        navigation.pop();
        showTopPanel();
    }

    private void showTopPanel() {
        Page top = navigation.peek().orElse(null);
        if (top == null) {
            overlay.setVisible(false);
            getRootPane().setDefaultButton(null);
            return;
        }
        JPanel panel = subPanels.get(top);
        overlay.showPanel(panel, titleOf(top), titleOf(navigation.peekBelow().orElse(section)));

        // Enter saves the form that is showing, and does nothing elsewhere.
        getRootPane().setDefaultButton(
                panel instanceof FormPage ? ((FormPage<?>) panel).getSaveButton() : null);
    }

    private String titleOf(Page page) {
        return page == Page.PRODUCT_FORM ? productForm.getTitle() : page.getTitle();
    }

    private void openAllStock() {
        openSection(Page.INVENTORY);
        inventoryView.showAll();
    }

    private void openLowStock() {
        openSection(Page.INVENTORY);
        inventoryView.showLowStock();
    }

    // ----- Forms -----

    /**
     * Opens the Add Product panel, or Edit Product when a product is given. {@code save}
     * returns true once the product is stored, which closes the panel.
     */
    public void openProductForm(ProductModel product, Predicate<ProductInput> save) {
        productForm.start(product, save);
        openPanel(Page.PRODUCT_FORM);
    }

    /**
     * Opens the purchase or sales bill form on the given product (-1 for the first one).
     * {@code save} returns true once the bill is stored, which closes the form.
     */
    public void openBillForm(Kind kind, int productId, Predicate<BillInput> save) {
        getBillForm(kind).start(productId, save);
        openPanel(Page.billForm(kind));
    }

    /** Sets what the purchase bill's "+ New product" button does. */
    public void setAddProductFromPurchaseHandler(Runnable handler) {
        addProductFromPurchase = handler;
    }

    /** Sets how the bill forms search for the text typed in their product box. */
    public void setProductSearch(Function<String, List<ProductModel>> search) {
        purchaseForm.setProductSearch(search);
        saleForm.setProductSearch(search);
    }

    /** Chooses a product on the purchase bill being entered. */
    public void selectPurchaseProduct(int productId) {
        purchaseForm.selectProduct(productId);
    }

    /** Clears the brand box; if the product form asked for the brand, goes back to it. */
    public void brandAdded(String name) {
        brandsView.clearInput();
        if (navigation.peek().orElse(null) == Page.BRANDS
                && navigation.peekBelow().orElse(null) == Page.PRODUCT_FORM) {
            productForm.selectBrand(name);
            goBack();
        }
    }

    /** Refreshes the Brands panel and the product and brand lists inside the forms. */
    public void displayFormOptions(List<ProductModel> products, List<BrandModel> brands) {
        brandsView.display(brands, products);
        productForm.setBrands(brands);
        purchaseForm.setProducts(products);
        saleForm.setProducts(products);
    }

    // ----- Notifications and messages -----

    public void setNotificationActions(NotificationActions actions) {
        notificationButton.setActions(actions);
    }

    public void displayNotifications(
            List<NotificationModel> pending, List<NotificationModel> processed) {
        notificationButton.display(pending, processed);
    }

    public void showError(String message) {
        Dialogs.showError(this, message);
    }

    public boolean confirm(String title, String message) {
        return Dialogs.confirm(this, title, message);
    }
}
