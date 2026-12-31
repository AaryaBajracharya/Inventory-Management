package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

/**
 * FIFO queue of low-stock notifications. A product raises one alert when it becomes low;
 * it can raise another only after it has been restocked above its threshold.
 */
public final class NotificationService {
    private static final int PROCESSED_LIMIT = 10;

    private final Queue<NotificationModel> queue = new ArrayDeque<>();
    private final Set<Integer> alertedProductIds = new HashSet<>();
    private final LinkedList<NotificationModel> processed = new LinkedList<>();

    /**
     * Updates pending alerts with the latest product details, dropping those for products that
     * were restocked or deleted, then enqueues an alert for each product that is newly low.
     */
    public void sync(List<ProductModel> lowStockProducts) {
        Map<Integer, ProductModel> lowById = new HashMap<>();
        for (ProductModel product : lowStockProducts) {
            lowById.put(product.getId(), product);
        }
        // One full turn of the queue: each alert leaves the front and rejoins at the back,
        // so the alerts that are kept stay in the same order.
        for (int remaining = queue.size(); remaining > 0; remaining--) {
            NotificationModel notification = queue.poll();
            ProductModel latest = lowById.get(notification.getProductId());
            if (latest != null) {
                queue.offer(notification.withProduct(latest));
            }
        }
        alertedProductIds.retainAll(lowById.keySet());
        for (ProductModel product : lowStockProducts) {
            if (alertedProductIds.add(product.getId())) {
                queue.offer(new NotificationModel(product));
            }
        }
    }

    /** Dequeues the oldest alert and moves it to the processed log. */
    public Optional<NotificationModel> processNext() {
        NotificationModel next = queue.poll();
        if (next == null) {
            return Optional.empty();
        }
        processed.addFirst(next);
        if (processed.size() > PROCESSED_LIMIT) {
            processed.removeLast();
        }
        return Optional.of(next);
    }

    public int processAll() {
        int count = 0;
        while (processNext().isPresent()) {
            count++;
        }
        return count;
    }

    /** Pending alerts, front of the queue first. */
    public ArrayList<NotificationModel> getPending() {
        return new ArrayList<>(queue);
    }

    /** Recently processed alerts, newest first. */
    public ArrayList<NotificationModel> getProcessed() {
        return new ArrayList<>(processed);
    }
}
