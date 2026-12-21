package model;

import java.util.Optional;
import java.util.Map;

public final class OrderService {
    private final InventoryRepository repository;

    public OrderService(InventoryRepository repository) {
        this.repository = repository;
    }

    public OrderModel enqueue(String customer, int productId, int quantity) {
        return repository.enqueueOrder(customer, productId, quantity);
    }

    public OrderModel enqueue(String customer, Map<Integer, Integer> requestedItems) {
        return repository.enqueueOrder(customer, requestedItems);
    }

    public Optional<OrderModel> peekNext() { return repository.peekNextOrder(); }
    public Optional<OrderModel> processNext() { return repository.processNextOrder(); }
}
