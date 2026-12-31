package controller;

import model.InventoryRepository;
import view.HomeView;

/** What every page controller shares: showing errors, and refreshing after a change. */
abstract class PageController {
    protected final HomeView view;
    protected final InventoryRepository repository;
    private final DashboardController dashboard;

    PageController(HomeView view, InventoryRepository repository, DashboardController dashboard) {
        this.view = view;
        this.repository = repository;
        this.dashboard = dashboard;
    }

    /** Redraws the pages this controller is responsible for. */
    protected abstract void refreshPage();

    protected final void refresh() {
        refreshPage();
        dashboard.refresh();
    }

    protected final void displayProducts() {
        view.getInventoryView().display(repository.getProducts());
    }

    /**
     * Runs an action, showing any validation or save error to the user.
     * Returns true if it succeeded.
     */
    protected final boolean attempt(Runnable action) {
        try {
            action.run();
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
            return false;
        }
    }
}
