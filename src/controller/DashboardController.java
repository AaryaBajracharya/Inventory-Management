package controller;

import java.util.List;
import model.*;
import model.BillModel.Kind;
import view.*;
import view.components.NotificationActions;

/** Handles the Overview page and the low-stock notification queue. */
final class DashboardController implements NotificationActions {
    private static final int RECENT_BILLS = 10;

    private final HomeView view;
    private final InventoryRepository repository;
    private final NotificationService notifications = new NotificationService();

    DashboardController(HomeView view, InventoryRepository repository) {
        this.view = view;
        this.repository = repository;
        view.setNotificationActions(this);
    }

    /** Runs after every change, so the open form pages never list stale products or brands. */
    void refresh() {
        List<ProductModel> products = repository.getProducts();
        List<ProductModel> lowStock = repository.getLowStockProducts();
        view.displayFormOptions(products, repository.getBrands());
        view.getDashboardView().displayFigures(repository.getTotalStock(),
                products.size(), lowStock.size(),
                repository.getBillsTotal(Kind.SALE), repository.getBillsTotal(Kind.PURCHASE));
        view.getDashboardView().displayRecentBills(repository.getRecentBills(RECENT_BILLS));
        notifications.sync(lowStock);
        displayNotifications();
    }

    @Override
    public void processNextNotification() {
        notifications.processNext();
        displayNotifications();
    }

    @Override
    public void processAllNotifications() {
        notifications.processAll();
        displayNotifications();
    }

    private void displayNotifications() {
        view.displayNotifications(notifications.getPending(), notifications.getProcessed());
    }
}
