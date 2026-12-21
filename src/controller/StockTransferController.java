package controller;

import java.util.LinkedList;
import model.InventoryRepository;
import model.InventoryService;
import model.StockTransferModel;
import model.StockTransferService;
import view.HomeView;
import view.HomeView.TransferInput;
import java.util.Optional;

public final class StockTransferController {
    private final HomeView view;
    private final InventoryRepository repository;
    private final StockTransferService transfers;
    private final InventoryService inventory;
    private final Runnable refreshDashboard;

    public StockTransferController(
            HomeView view, InventoryRepository repository,
            StockTransferService transfers, InventoryService inventory, Runnable refreshDashboard) {
        this.view = view;
        this.repository = repository;
        this.transfers = transfers;
        this.inventory = inventory;
        this.refreshDashboard = refreshDashboard;
        view.setTransferHandlers(
                this::create, this::complete, this::cancel, this::removeCancelled,
                this::previous, this::next);
        refresh();
    }

    private void create() {
        Optional<TransferInput> input =
                view.promptTransfer(repository.getProducts(), repository.getLocations());
        if (!input.isPresent()) return;
        try {
            TransferInput data = input.get();
            StockTransferModel transfer = transfers.create(
                    data.getProductId(), data.getQuantity(),
                    data.getSource(), data.getDestination());
            inventory.clearHistoryForExternalChange("a stock transfer");
            view.showStatus("LinkedList transfer #" + transfer.getId() + " inserted at position "
                    + repository.getTransfers().size() + ".");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void complete(int id) {
        try {
            transfers.complete(id);
            inventory.clearHistoryForExternalChange("a stock transfer");
            view.showStatus("Transfer completed; stock moved between locations.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void cancel(int id) {
        try {
            transfers.cancel(id);
            inventory.clearHistoryForExternalChange("a stock transfer");
            view.showStatus("Pending transfer cancelled.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void removeCancelled(int id) {
        try {
            transfers.removeCancelled(id);
            inventory.clearHistoryForExternalChange("a stock transfer");
            view.showStatus("Cancelled transfer removed from LinkedList.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void previous() {
        Optional<StockTransferModel> current = repository.previousTransfer();
        view.showStatus(current.isPresent()
                ? "LinkedList previous: transfer #" + current.get().getId()
                : "No transfer to navigate.");
        refresh();
    }

    private void next() {
        Optional<StockTransferModel> current = repository.nextTransfer();
        view.showStatus(current.isPresent()
                ? "LinkedList next: transfer #" + current.get().getId()
                : "No transfer to navigate.");
        refresh();
    }

    private void refresh() {
        LinkedList<StockTransferModel> list = repository.getTransfers();
        view.displayTransfers(list, repository.getCurrentTransferIndex());
        refreshDashboard.run();
    }
}
