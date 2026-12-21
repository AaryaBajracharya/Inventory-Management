package controller;

import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;
import model.InventoryRepository;
import model.InventoryService;
import model.OrderModel;
import model.OrderService;
import view.HomeView;
import view.HomeView.OrderInput;

public final class OrderController {
    private final HomeView view;
    private final InventoryRepository repository;
    private final OrderService orders;
    private final InventoryService inventory;
    private final Runnable refreshDashboard;

    public OrderController(
            HomeView view, InventoryRepository repository,
            OrderService orders, InventoryService inventory, Runnable refreshDashboard) {
        this.view = view;
        this.repository = repository;
        this.orders = orders;
        this.inventory = inventory;
        this.refreshDashboard = refreshDashboard;
        view.setOrderHandlers(this::enqueue, this::processNext, this::peekNext);
        refresh();
    }

    private void enqueue() {
        Optional<OrderInput> input = view.promptOrder(repository.getProducts());
        if (!input.isPresent()) return;
        try {
            OrderInput order = input.get();
            Map<Integer, Integer> items = new LinkedHashMap<>();
            for (HomeView.OrderLineInput item : order.getItems()) {
                items.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            }
            OrderModel added = orders.enqueue(order.getCustomer(), items);
            inventory.clearHistoryForExternalChange("an order change");
            view.showStatus("ArrayDeque queue enqueue O(1): order #" + added.getId()
                    + " added at REAR.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void processNext() {
        try {
            Optional<OrderModel> processed = orders.processNext();
            if (processed.isPresent()) {
                inventory.clearHistoryForExternalChange("an order change");
            }
            view.showStatus(processed.isPresent()
                    ? "ArrayDeque dequeue O(1): processed order #" + processed.get().getId()
                    : "Queue is empty.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void peekNext() {
        Optional<OrderModel> next = orders.peekNext();
        view.showStatus(next.isPresent()
                ? "Queue peek O(1): order #" + next.get().getId()
                        + " for " + next.get().getCustomer()
                : "Queue is empty.");
    }

    private void refresh() {
        view.displayOrders(repository.getPendingOrders(), repository.getProcessedOrders());
        view.displayProducts(repository.getProducts());
        refreshDashboard.run();
    }
}
