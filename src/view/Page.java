package view;

import model.BillModel.Kind;

/** The main pages, which fill the window, and the sub-panels, which open on top of them. */
enum Page {
    DASHBOARD("Overview", true),
    INVENTORY("Inventory", true),
    PURCHASES("Purchase Bill", true),
    SALES("Sales Bill", true),
    PRODUCT_FORM("Product", false),
    BRANDS("Brands", false),
    PURCHASE_FORM("New Purchase Bill (Add Stock)", false),
    SALE_FORM("New Sales Bill", false);

    private final String title;
    private final boolean section;

    Page(String title, boolean section) {
        this.title = title;
        this.section = section;
    }

    String getTitle() { return title; }

    /** True for a main page, which has its own sidebar button; false for a sub-panel. */
    boolean isSection() { return section; }

    static Page billForm(Kind kind) {
        return kind == Kind.PURCHASE ? PURCHASE_FORM : SALE_FORM;
    }
}
