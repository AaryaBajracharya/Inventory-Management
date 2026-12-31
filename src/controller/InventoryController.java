package controller;

import model.InventoryRepository;
import view.HomeView;

/** Starts the main window: creates one controller per page and shows the saved data. */
public final class InventoryController {
    public InventoryController(HomeView view, InventoryRepository repository) {
        DashboardController dashboard = new DashboardController(view, repository);
        BillController bills = new BillController(view, repository, dashboard);
        new ProductController(view, repository, dashboard, bills);
        new BrandController(view, repository, dashboard);

        bills.refreshPage();
        dashboard.refresh();
    }

    /** Opens the main window on the given data. */
    public static void openHome(InventoryRepository repository) {
        HomeView home = new HomeView();
        new InventoryController(home, repository);
        home.setVisible(true);
    }
}
