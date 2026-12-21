package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Optional;

public final class InventoryService {
    private final InventoryRepository repository;
    private final Deque<InventoryAction> undoStack = new ArrayDeque<>();
    private final Deque<InventoryAction> redoStack = new ArrayDeque<>();
    private final ArrayList<String> history = new ArrayList<>();

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public ProductModel addProduct(
            String modelNo, String name, String brand, String category, String subcategory,
            double mrp, double wholesalePrice, int stock, int reorderThreshold) {
        ProductModel added = repository.addProduct(
                modelNo, name, brand, category, subcategory, mrp,
                wholesalePrice, stock, reorderThreshold);
        record(new InventoryAction(
                InventoryAction.Type.ADD, null, added, "Added " + added.getName()));
        return added;
    }

    public boolean updateProduct(
            int id, String modelNo, String name, String brand, String category,
            String subcategory, double mrp, double wholesalePrice, int stock,
            int reorderThreshold) {
        ProductModel before = repository.getProduct(id).orElse(null);
        if (before == null) {
            return false;
        }
        if (!repository.updateProduct(id, modelNo, name, brand, category,
                subcategory, mrp, wholesalePrice, stock, reorderThreshold)) {
            return false;
        }
        ProductModel after = repository.getProduct(id).get();
        record(new InventoryAction(
                InventoryAction.Type.UPDATE, before, after, "Updated " + after.getName()));
        return true;
    }

    public boolean deleteProduct(int id) {
        ProductModel before = repository.getProduct(id).orElse(null);
        if (before == null || !repository.deleteProduct(id)) {
            return false;
        }
        record(new InventoryAction(
                InventoryAction.Type.DELETE, before, null, "Deleted " + before.getName()));
        return true;
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void clearHistoryForExternalChange(String description) {
        undoStack.clear();
        redoStack.clear();
        addHistory("Undo/redo reset after " + description);
    }

    public Optional<String> undo() {
        if (undoStack.isEmpty()) {
            return Optional.empty();
        }
        InventoryAction action = undoStack.peek();
        apply(action, false);
        undoStack.pop();
        redoStack.push(action);
        addHistory("Undo: " + action.getDescription());
        return Optional.of(action.getDescription());
    }

    public Optional<String> redo() {
        if (redoStack.isEmpty()) {
            return Optional.empty();
        }
        InventoryAction action = redoStack.peek();
        apply(action, true);
        redoStack.pop();
        undoStack.push(action);
        addHistory("Redo: " + action.getDescription());
        return Optional.of(action.getDescription());
    }

    public ArrayList<String> getRecentHistory() {
        ArrayList<String> recent = new ArrayList<>();
        for (int i = history.size() - 1; i >= 0 && recent.size() < 8; i--) {
            recent.add(history.get(i));
        }
        return recent;
    }

    private void record(InventoryAction action) {
        undoStack.push(action);
        redoStack.clear();
        addHistory(action.getDescription());
    }

    private void apply(InventoryAction action, boolean forward) {
        InventoryAction.Type type = action.getType();
        if (type == InventoryAction.Type.ADD) {
            if (forward) {
                repository.restoreProduct(action.getAfter());
            } else {
                requireMutation(repository.deleteProduct(action.getAfter().getId()));
            }
        } else if (type == InventoryAction.Type.DELETE) {
            if (forward) {
                requireMutation(repository.deleteProduct(action.getBefore().getId()));
            } else {
                repository.restoreProduct(action.getBefore());
            }
        } else {
            ProductModel product = forward ? action.getAfter() : action.getBefore();
            requireMutation(repository.updateProduct(
                    product.getId(), product.getModelNo(), product.getName(), product.getBrand(),
                    product.getCategory(), product.getSubcategory(), product.getMrp(),
                    product.getWholesalePrice(), product.getStock(),
                    product.getReorderThreshold()));
        }
    }

    private void requireMutation(boolean succeeded) {
        if (!succeeded) {
            throw new IllegalStateException("The product changed before the action could be applied.");
        }
    }

    private void addHistory(String description) {
        history.add(description);
        if (history.size() > 30) {
            history.remove(0);
        }
    }
}
