package model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class InventoryRepository {
    public static final String DEFAULT_LOCATION = "Main Warehouse";

    private final Path storageFile;
    private State state;
    private final ArrayDeque<OrderModel> orderQueue = new ArrayDeque<>();

    public InventoryRepository(Path storageFile) throws IOException {
        this.storageFile = storageFile;
        if (Files.exists(storageFile)) {
            try (ObjectInputStream input =
                    new ObjectInputStream(Files.newInputStream(storageFile))) {
                state = (State) input.readObject();
            } catch (ClassNotFoundException | ClassCastException exception) {
                throw new IOException("Could not read the saved inventory data.", exception);
            }
        } else {
            state = createInitialState();
            save();
        }
        orderQueue.addAll(state.pendingOrders);
    }

    public ArrayList<ProductModel> getProducts() {
        return new ArrayList<>(state.products);
    }

    public Optional<ProductModel> getProduct(int id) {
        return state.products.stream().filter(product -> product.getId() == id).findFirst();
    }

    public Optional<ProductModel> getProductAt(int index) {
        if (index < 0 || index >= state.products.size()) {
            return Optional.empty();
        }
        return Optional.of(state.products.get(index));
    }

    public ProductModel addProduct(
            String modelNo, String name, String brand, String category, String subcategory,
            double mrp, double wholesalePrice, int stock, int reorderThreshold) {
        ensureUniqueModelNo(modelNo, 0);
        ProductModel product = new ProductModel(
                state.nextProductId++, modelNo, name, brand, category, subcategory,
                mrp, wholesalePrice, stock, reorderThreshold);
        state.products.add(product);
        state.locationStocks.put(product.getId(), new TreeMap<>());
        state.locationStocks.get(product.getId()).put(DEFAULT_LOCATION, stock);
        save();
        return product;
    }

    public boolean updateProduct(
            int id, String modelNo, String name, String brand, String category,
            String subcategory, double mrp, double wholesalePrice, int stock,
            int reorderThreshold) {
        Optional<ProductModel> existing = getProduct(id);
        if (!existing.isPresent()) {
            return false;
        }
        ensureUniqueModelNo(modelNo, id);
        ProductModel updated = new ProductModel(
                id, modelNo, name, brand, category, subcategory,
                mrp, wholesalePrice, stock, reorderThreshold);
        int reservedForOrders = 0;
        for (OrderModel order : orderQueue) {
            for (OrderItemModel item : order.getItems()) {
                if (item.getProductId() == id) {
                    reservedForOrders += item.getQuantity();
                }
            }
        }
        if (stock < reservedForOrders) {
            throw new IllegalArgumentException(
                    "Stock cannot be lower than the quantity reserved by pending orders.");
        }
        TreeMap<String, Integer> locations = state.locationStocks.get(id);
        int nonWarehouseStock = 0;
        for (Map.Entry<String, Integer> entry : locations.entrySet()) {
            if (!DEFAULT_LOCATION.equals(entry.getKey())) {
                nonWarehouseStock += entry.getValue();
            }
        }
        if (stock < nonWarehouseStock) {
            throw new IllegalArgumentException(
                    "Stock cannot be lower than the quantity already transferred out.");
        }
        locations.put(DEFAULT_LOCATION, stock - nonWarehouseStock);
        replaceProduct(updated);
        save();
        return true;
    }

    public boolean deleteProduct(int id) {
        ProductModel product = getProduct(id).orElse(null);
        if (product == null) {
            return false;
        }
        if (isProductReferenced(id)) {
            throw new IllegalArgumentException(
                    "This product has order or transfer history and cannot be deleted.");
        }
        state.products.remove(product);
        state.locationStocks.remove(id);
        save();
        return true;
    }

    public void restoreProduct(ProductModel product) {
        ensureUniqueModelNo(product.getModelNo(), product.getId());
        if (getProduct(product.getId()).isPresent()) {
            throw new IllegalArgumentException("That product ID already exists.");
        }
        state.products.add(product);
        TreeMap<String, Integer> locations = new TreeMap<>();
        locations.put(DEFAULT_LOCATION, product.getStock());
        state.locationStocks.put(product.getId(), locations);
        state.nextProductId = Math.max(state.nextProductId, product.getId() + 1);
        save();
    }

    public ArrayList<ProductModel> searchProducts(String query) {
        String text = query == null ? "" : query.trim().toLowerCase();
        ArrayList<ProductModel> matches = new ArrayList<>();
        for (ProductModel product : state.products) {
            if (product.getName().toLowerCase().contains(text)
                    || product.getModelNo().toLowerCase().contains(text)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public ArrayList<ProductModel> getProductsSorted(String field, boolean ascending) {
        ArrayList<ProductModel> sorted = getProducts();
        Comparator<ProductModel> comparator;
        if ("MRP".equals(field)) {
            comparator = Comparator.comparingDouble(ProductModel::getMrp);
        } else if ("Stock".equals(field)) {
            comparator = Comparator.comparingInt(ProductModel::getStock);
        } else if ("Brand".equals(field)) {
            comparator = Comparator.comparing(ProductModel::getBrand, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(ProductModel::getName, String.CASE_INSENSITIVE_ORDER);
        }
        sorted.sort(ascending ? comparator : comparator.reversed());
        return sorted;
    }

    public ArrayList<ProductModel> filterProducts(
            String category, String brand, boolean lowStockOnly) {
        String categoryFilter = category == null ? "" : category.trim();
        String brandFilter = brand == null ? "" : brand.trim();
        ArrayList<ProductModel> filtered = new ArrayList<>();
        for (ProductModel product : state.products) {
            boolean categoryMatches = categoryFilter.isEmpty()
                    || product.getCategory().equalsIgnoreCase(categoryFilter);
            boolean brandMatches = brandFilter.isEmpty()
                    || product.getBrand().equalsIgnoreCase(brandFilter);
            boolean stockMatches = !lowStockOnly
                    || product.getStock() <= product.getReorderThreshold();
            if (categoryMatches && brandMatches && stockMatches) {
                filtered.add(product);
            }
        }
        return filtered;
    }

    public ArrayList<ProductModel> getLowStockProducts() {
        ArrayList<ProductModel> lowStock = new ArrayList<>();
        for (ProductModel product : state.products) {
            if (product.getStock() <= product.getReorderThreshold()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    public ArrayList<CategoryModel> getCategories() {
        return new ArrayList<>(state.categories);
    }

    public void addCategory(String name) {
        ensureUniqueCategoryName(name, 0);
        state.categories.add(new CategoryModel(state.nextCategoryId++, name));
        save();
    }

    public void renameCategory(int id, String newName) {
        ensureUniqueCategoryName(newName, id);
        CategoryModel category = getCategory(id).orElseThrow(
                () -> new IllegalArgumentException("Category no longer exists."));
        CategoryModel renamed = new CategoryModel(id, newName);
        state.categories.set(state.categories.indexOf(category), renamed);
        for (int i = 0; i < state.products.size(); i++) {
            ProductModel product = state.products.get(i);
            if (product.getCategory().equalsIgnoreCase(category.getName())) {
                state.products.set(i, new ProductModel(
                        product.getId(), product.getModelNo(), product.getName(),
                        product.getBrand(), renamed.getName(), product.getSubcategory(),
                        product.getMrp(), product.getWholesalePrice(), product.getStock(),
                        product.getReorderThreshold()));
            }
        }
        save();
    }

    public boolean deleteCategory(int id) {
        CategoryModel category = getCategory(id).orElse(null);
        if (category == null) {
            return false;
        }
        boolean used = state.products.stream().anyMatch(product ->
                product.getCategory().equalsIgnoreCase(category.getName()));
        if (used) {
            throw new IllegalArgumentException(
                    "Reassign this category's products before deleting it.");
        }
        state.categories.remove(category);
        save();
        return true;
    }

    public Optional<CategoryModel> getCategory(int id) {
        return state.categories.stream().filter(category -> category.getId() == id).findFirst();
    }

    public ArrayList<CategoryModel> searchCategories(String query) {
        String text = query == null ? "" : query.trim().toLowerCase();
        ArrayList<CategoryModel> matches = new ArrayList<>();
        for (CategoryModel category : state.categories) {
            if (category.getName().toLowerCase().contains(text)) {
                matches.add(category);
            }
        }
        return matches;
    }

    public ArrayList<OrderModel> getPendingOrders() {
        return new ArrayList<>(orderQueue);
    }

    public ArrayList<OrderModel> getProcessedOrders() {
        return new ArrayList<>(state.processedOrders);
    }

    public Optional<OrderModel> peekNextOrder() {
        return Optional.ofNullable(orderQueue.peekFirst());
    }

    public OrderModel enqueueOrder(String customer, int productId, int quantity) {
        HashMap<Integer, Integer> requestedItems = new HashMap<>();
        requestedItems.put(productId, quantity);
        return enqueueOrder(customer, requestedItems);
    }

    public OrderModel enqueueOrder(String customer, Map<Integer, Integer> requestedItems) {
        if (customer == null || customer.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException("Add at least one product to the order.");
        }
        ArrayList<OrderItemModel> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> requested : requestedItems.entrySet()) {
            int productId = requested.getKey();
            Integer requestedQuantity = requested.getValue();
            if (requestedQuantity == null || requestedQuantity <= 0) {
                throw new IllegalArgumentException("Order quantities must be greater than zero.");
            }
            int quantity = requestedQuantity;
            ProductModel product = getProduct(productId).orElseThrow(
                    () -> new IllegalArgumentException("Select an existing product."));
            int reserved = 0;
            for (OrderModel order : orderQueue) {
                for (OrderItemModel item : order.getItems()) {
                    if (item.getProductId() == productId) {
                        reserved += item.getQuantity();
                    }
                }
            }
            if (product.getStock() - reserved < quantity) {
                throw new IllegalArgumentException(
                        "Not enough unreserved stock for " + product.getName() + ".");
            }
            items.add(new OrderItemModel(
                    productId, product.getName(), quantity,
                    product.getMrp(), product.getWholesalePrice()));
        }
        OrderModel order = new OrderModel(
                state.nextOrderId++, customer.trim(), items,
                LocalDateTime.now(), OrderModel.Status.PENDING);
        orderQueue.addLast(order);
        syncPendingOrders();
        save();
        return order;
    }

    public Optional<OrderModel> processNextOrder() {
        OrderModel order = orderQueue.peekFirst();
        if (order == null) {
            return Optional.empty();
        }
        for (OrderItemModel item : order.getItems()) {
            ProductModel product = getProduct(item.getProductId()).orElse(null);
            if (product == null || product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock; the order remains at the front of the queue.");
            }
        }
        orderQueue.removeFirst();
        syncPendingOrders();
        for (OrderItemModel item : order.getItems()) {
            ProductModel product = getProduct(item.getProductId()).get();
            changeStock(product.getId(), product.getStock() - item.getQuantity());
        }
        OrderModel processed = order.withStatus(OrderModel.Status.PROCESSED);
        state.processedOrders.add(processed);
        save();
        return Optional.of(processed);
    }

    public LinkedList<StockTransferModel> getTransfers() {
        return new LinkedList<>(state.transfers);
    }

    public int getCurrentTransferIndex() {
        return state.currentTransferIndex;
    }

    public StockTransferModel createTransfer(
            int productId, int quantity, String source, String destination) {
        ProductModel product = getProduct(productId).orElseThrow(
                () -> new IllegalArgumentException("Select an existing product."));
        String from = requireText(source, "Source location");
        String to = requireText(destination, "Destination location");
        if (from.equalsIgnoreCase(to)) {
            throw new IllegalArgumentException("Source and destination must be different.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Transfer quantity must be greater than zero.");
        }
        if (getLocationStock(productId, from) < quantity) {
            throw new IllegalArgumentException("Not enough stock at the source location.");
        }
        int reservedAtSource = 0;
        for (StockTransferModel pending : state.transfers) {
            if (pending.getProductId() == productId
                    && pending.getStatus() == StockTransferModel.Status.PENDING
                    && pending.getSource().equalsIgnoreCase(from)) {
                reservedAtSource += pending.getQuantity();
            }
        }
        int reservedForOrders = 0;
        for (OrderModel order : orderQueue) {
            for (OrderItemModel item : order.getItems()) {
                if (item.getProductId() == productId) {
                    reservedForOrders += item.getQuantity();
                }
            }
        }
        if (getLocationStock(productId, from) - reservedAtSource - reservedForOrders < quantity) {
            throw new IllegalArgumentException(
                    "Not enough unreserved stock at the source location.");
        }
        StockTransferModel transfer = new StockTransferModel(
                state.nextTransferId++, productId, product.getName(), quantity,
                from, to, LocalDateTime.now(), StockTransferModel.Status.PENDING);
        state.transfers.add(transfer);
        state.currentTransferIndex = state.transfers.size() - 1;
        save();
        return transfer;
    }

    public Optional<StockTransferModel> completeTransfer(int transferId) {
        int index = findTransferIndex(transferId);
        if (index < 0) {
            return Optional.empty();
        }
        StockTransferModel transfer = state.transfers.get(index);
        if (transfer.getStatus() != StockTransferModel.Status.PENDING) {
            throw new IllegalArgumentException("Only pending transfers can be completed.");
        }
        TreeMap<String, Integer> balances = state.locationStocks.get(transfer.getProductId());
        int sourceStock = balances.getOrDefault(transfer.getSource(), 0);
        if (sourceStock < transfer.getQuantity()) {
            throw new IllegalArgumentException("Source location no longer has enough stock.");
        }
        balances.put(transfer.getSource(), sourceStock - transfer.getQuantity());
        balances.put(transfer.getDestination(),
                balances.getOrDefault(transfer.getDestination(), 0) + transfer.getQuantity());
        StockTransferModel completed = transfer.withStatus(StockTransferModel.Status.COMPLETED);
        state.transfers.set(index, completed);
        state.currentTransferIndex = index;
        save();
        return Optional.of(completed);
    }

    public boolean cancelTransfer(int transferId) {
        int index = findTransferIndex(transferId);
        if (index < 0) {
            return false;
        }
        StockTransferModel transfer = state.transfers.get(index);
        if (transfer.getStatus() != StockTransferModel.Status.PENDING) {
            throw new IllegalArgumentException("Only pending transfers can be cancelled.");
        }
        state.transfers.set(index, transfer.withStatus(StockTransferModel.Status.CANCELLED));
        state.currentTransferIndex = index;
        save();
        return true;
    }

    public Optional<StockTransferModel> currentTransfer() {
        if (state.currentTransferIndex < 0 || state.currentTransferIndex >= state.transfers.size()) {
            return Optional.empty();
        }
        return Optional.of(state.transfers.get(state.currentTransferIndex));
    }

    public Optional<StockTransferModel> previousTransfer() {
        if (state.currentTransferIndex <= 0) {
            return Optional.empty();
        }
        state.currentTransferIndex--;
        return currentTransfer();
    }

    public Optional<StockTransferModel> nextTransfer() {
        if (state.currentTransferIndex + 1 >= state.transfers.size()) {
            return Optional.empty();
        }
        state.currentTransferIndex++;
        return currentTransfer();
    }

    public boolean removeCancelledTransfer(int transferId) {
        int index = findTransferIndex(transferId);
        if (index < 0 || state.transfers.get(index).getStatus()
                != StockTransferModel.Status.CANCELLED) {
            return false;
        }
        state.transfers.remove(index);
        if (state.transfers.isEmpty()) {
            state.currentTransferIndex = -1;
        } else if (index <= state.currentTransferIndex) {
            state.currentTransferIndex = Math.max(0, state.currentTransferIndex - 1);
        }
        save();
        return true;
    }

    public int getLocationStock(int productId, String location) {
        TreeMap<String, Integer> balances = state.locationStocks.get(productId);
        return balances == null ? 0 : balances.getOrDefault(location, 0);
    }

    public ArrayList<String> getLocations() {
        java.util.TreeSet<String> locations = new java.util.TreeSet<>();
        locations.add(DEFAULT_LOCATION);
        for (TreeMap<String, Integer> balances : state.locationStocks.values()) {
            locations.addAll(balances.keySet());
        }
        return new ArrayList<>(locations);
    }

    /** Total units on hand across every product in the catalogue. */
    public long getTotalStock() {
        long total = 0;
        for (ProductModel product : state.products) {
            total += product.getStock();
        }
        return total;
    }

    /** Money in: selling value of all processed orders. */
    public double getTotalCredit() {
        double total = 0;
        for (OrderModel order : state.processedOrders) {
            for (OrderItemModel item : order.getItems()) {
                total += item.getQuantity() * item.getUnitPrice();
            }
        }
        return total;
    }

    /** Money out: wholesale cost of the goods sold in processed orders. */
    public double getTotalDebit() {
        double total = 0;
        for (OrderModel order : state.processedOrders) {
            for (OrderItemModel item : order.getItems()) {
                double currentCost = getProduct(item.getProductId())
                        .map(ProductModel::getWholesalePrice).orElse(0.0);
                total += item.getQuantity() * item.getUnitCostOr(currentCost);
            }
        }
        return total;
    }

    public int getPendingOrderCount() { return orderQueue.size(); }
    public int getLowStockCount() { return getLowStockProducts().size(); }

    private State createInitialState() {
        State initial = new State();
        initial.categories.add(new CategoryModel(initial.nextCategoryId++, "General"));
        addSeedProduct(initial, "PRD-001", "Product 1", "Sample", "General", "Default",
                10.99, 8.00, 10, 3);
        addSeedProduct(initial, "PRD-002", "Product 2", "Sample", "General", "Default",
                19.99, 15.00, 20, 5);
        addSeedProduct(initial, "PRD-003", "Product 3", "Sample", "General", "Default",
                5.49, 4.00, 15, 4);
        return initial;
    }

    private void addSeedProduct(
            State target, String modelNo, String name, String brand, String category,
            String subcategory, double mrp, double wholesale, int stock, int threshold) {
        ProductModel product = new ProductModel(
                target.nextProductId++, modelNo, name, brand, category, subcategory,
                mrp, wholesale, stock, threshold);
        target.products.add(product);
        TreeMap<String, Integer> locations = new TreeMap<>();
        locations.put(DEFAULT_LOCATION, stock);
        target.locationStocks.put(product.getId(), locations);
    }

    private void ensureUniqueModelNo(String modelNo, int excludedId) {
        if (modelNo == null || modelNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Model No cannot be empty.");
        }
        boolean duplicate = state.products.stream().anyMatch(product ->
                product.getId() != excludedId
                        && product.getModelNo().equalsIgnoreCase(modelNo.trim()));
        if (duplicate) {
            throw new IllegalArgumentException("Model No already exists.");
        }
    }

    private void ensureUniqueCategoryName(String name, int excludedId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        boolean duplicate = state.categories.stream().anyMatch(category ->
                category.getId() != excludedId
                        && category.getName().equalsIgnoreCase(name.trim()));
        if (duplicate) {
            throw new IllegalArgumentException("Category already exists.");
        }
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private boolean isProductReferenced(int id) {
        for (OrderModel order : orderQueue) {
            if (orderReferencesProduct(order, id)) {
                return true;
            }
        }
        for (OrderModel order : state.processedOrders) {
            if (orderReferencesProduct(order, id)) {
                return true;
            }
        }
        for (StockTransferModel transfer : state.transfers) {
            if (transfer.getProductId() == id) {
                return true;
            }
        }
        return false;
    }

    private boolean orderReferencesProduct(OrderModel order, int id) {
        return order.getItems().stream().anyMatch(item -> item.getProductId() == id);
    }

    private int findTransferIndex(int id) {
        for (int i = 0; i < state.transfers.size(); i++) {
            if (state.transfers.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void changeStock(int productId, int newStock) {
        ProductModel product = getProduct(productId).orElseThrow(
                () -> new IllegalArgumentException("Product no longer exists."));
        TreeMap<String, Integer> balances = state.locationStocks.get(productId);
        int remaining = newStock;
        for (Map.Entry<String, Integer> entry : balances.entrySet()) {
            int amount = Math.min(entry.getValue(), remaining);
            entry.setValue(amount);
            remaining -= amount;
        }

        if (remaining > 0) {
            balances.put(DEFAULT_LOCATION,
                    balances.getOrDefault(DEFAULT_LOCATION, 0) + remaining);
        }
        replaceProduct(new ProductModel(
                product.getId(), product.getModelNo(), product.getName(), product.getBrand(),
                product.getCategory(), product.getSubcategory(), product.getMrp(),
                product.getWholesalePrice(), newStock, product.getReorderThreshold()));
    }

    private void syncPendingOrders() {
        state.pendingOrders.clear();
        state.pendingOrders.addAll(orderQueue);
    }

    private void replaceProduct(ProductModel replacement) {
        for (int i = 0; i < state.products.size(); i++) {
            if (state.products.get(i).getId() == replacement.getId()) {
                state.products.set(i, replacement);
                return;
            }
        }
    }

    private void save() {
        try {
            Path parent = storageFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temporary = storageFile.resolveSibling(storageFile.getFileName() + ".tmp");
            try (ObjectOutputStream output =
                    new ObjectOutputStream(Files.newOutputStream(temporary))) {
                output.writeObject(state);
            }
            try {
                Files.move(temporary, storageFile, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, storageFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save inventory data: "
                    + exception.getMessage(), exception);
        }
    }

    private static final class State implements Serializable {
        private static final long serialVersionUID = 1L;
        private final ArrayList<ProductModel> products = new ArrayList<>();
        private final List<CategoryModel> categories = new ArrayList<>();
        private final ArrayList<OrderModel> pendingOrders = new ArrayList<>();
        private final ArrayList<OrderModel> processedOrders = new ArrayList<>();
        private final LinkedList<StockTransferModel> transfers = new LinkedList<>();
        private final HashMap<Integer, TreeMap<String, Integer>> locationStocks = new HashMap<>();
        private int nextProductId = 1;
        private int nextCategoryId = 1;
        private int nextOrderId = 1;
        private int nextTransferId = 1;
        private int currentTransferIndex = -1;
    }
}
