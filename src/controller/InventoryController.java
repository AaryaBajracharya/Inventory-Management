package controller;

import model.CategoryService;
import model.InventoryRepository;
import model.InventoryService;
import model.OrderService;
import model.StockTransferService;
import view.HomeView;

public final class InventoryController {
    private final HomeView view;
    private final InventoryRepository repository;
    private final InventoryService inventory;

    public InventoryController(HomeView view, InventoryRepository repository) {
        this.view = view;
        this.repository = repository;
        this.inventory = new InventoryService(repository);
        Runnable refreshDashboard = this::refreshDashboard;
        new ProductController(view, repository, inventory, refreshDashboard);
        new CategoryController(view, repository, new CategoryService(repository),
                inventory, refreshDashboard);
        new OrderController(view, repository, new OrderService(repository),
                inventory, refreshDashboard);
        new StockTransferController(
                view, repository, new StockTransferService(repository),
                inventory, refreshDashboard);
        refreshDashboard();
    }

    private void refreshDashboard() {
        view.displayDashboard(
                repository.getProducts().size(),
                repository.getPendingOrderCount(),
                repository.getLowStockCount(),
                repository.getTransfers().size(),
                repository.getLowStockProducts(),
                repository.getTransfers());
        view.displayTotals(repository.getTotalStock(),
                repository.getTotalCredit(), repository.getTotalDebit());
        view.displayActionHistory(
                inventory.getRecentHistory(), inventory.canUndo(), inventory.canRedo());
    }
}
