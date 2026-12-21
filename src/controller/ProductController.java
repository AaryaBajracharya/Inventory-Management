package controller;

import java.util.ArrayList;
import java.util.Optional;
import model.CategoryModel;
import model.InventoryRepository;
import model.InventoryService;
import model.ProductModel;
import view.HomeView;
import view.HomeView.FilterInput;
import view.HomeView.ProductInput;

public final class ProductController {
    private final HomeView view;
    private final InventoryRepository repository;
    private final InventoryService inventory;
    private final Runnable refreshDashboard;

    public ProductController(
            HomeView view, InventoryRepository repository,
            InventoryService inventory, Runnable refreshDashboard) {
        this.view = view;
        this.repository = repository;
        this.inventory = inventory;
        this.refreshDashboard = refreshDashboard;
        view.setProductHandlers(
                this::addProduct, this::editProduct, this::deleteProduct,
                this::searchProducts, this::sortProducts,
                this::undo, this::redo);
        view.setProductFilterHandler(this::filterProducts);
        refreshProducts();
    }

    private void addProduct() {
        Optional<ProductInput> input =
                view.promptProduct(null, repository.getCategories());
        if (!input.isPresent()) return;
        try {
            ProductInput product = input.get();
            validateCategory(product.getCategory());
            ProductModel added = inventory.addProduct(
                    product.getModelNo(), product.getName(), product.getBrand(),
                    product.getCategory(), product.getSubcategory(), product.getMrp(),
                    product.getWholesalePrice(), product.getStock(),
                    product.getReorderThreshold());
            view.showStatus("ArrayList append (amortised O(1)): added " + added.getModelNo());
            refreshProducts();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void editProduct(int id) {
        Optional<ProductModel> selected = repository.getProduct(id);
        if (!selected.isPresent()) {
            view.showError("The selected product no longer exists.");
            refreshProducts();
            return;
        }
        Optional<ProductInput> input =
                view.promptProduct(selected.get(), repository.getCategories());
        if (!input.isPresent()) return;
        try {
            ProductInput product = input.get();
            validateCategory(product.getCategory());
            if (inventory.updateProduct(
                    id, product.getModelNo(), product.getName(), product.getBrand(),
                    product.getCategory(), product.getSubcategory(), product.getMrp(),
                    product.getWholesalePrice(), product.getStock(),
                    product.getReorderThreshold())) {
                view.showStatus("ArrayList product updated; undo snapshot saved.");
                refreshProducts();
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void deleteProduct(int id) {
        Optional<ProductModel> selected = repository.getProduct(id);
        if (!selected.isPresent()) {
            view.showError("The selected product no longer exists.");
            refreshProducts();
            return;
        }
        if (!view.confirmProductDeletion(selected.get().getName())) return;
        try {
            inventory.deleteProduct(id);
            view.showStatus("ArrayList product removed; undo snapshot saved.");
            refreshProducts();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void searchProducts(String query) {
        ArrayList<ProductModel> results = repository.searchProducts(query);
        view.displayProducts(results);
        view.showStatus("Linear ArrayList search checked " + repository.getProducts().size()
                + " products (O(n)); found " + results.size());
    }

    private void sortProducts(String field) {
        view.displayProducts(repository.getProductsSorted(field, true));
        view.showStatus("ArrayList sorted by " + field + " (O(n log n)).");
    }

    private void filterProducts(FilterInput filter) {
        ArrayList<ProductModel> results = repository.filterProducts(
                filter.getCategory(), filter.getBrand(), filter.isLowStockOnly());
        view.displayProducts(results);
        view.showStatus("Category/brand/low-stock filter returned " + results.size()
                + " products.");
    }

    private void undo() {
        try {
            Optional<String> result = inventory.undo();
            view.showStatus(result.isPresent() ? "Undo: " + result.get() : "Nothing to undo.");
            refreshProducts();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void redo() {
        try {
            Optional<String> result = inventory.redo();
            view.showStatus(result.isPresent() ? "Redo: " + result.get() : "Nothing to redo.");
            refreshProducts();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void validateCategory(String category) {
        boolean exists = repository.getCategories().stream()
                .anyMatch(item -> item.getName().equalsIgnoreCase(category.trim()));
        if (!exists) {
            throw new IllegalArgumentException("Create the category before assigning it to a product.");
        }
    }

    private void refreshProducts() {
        view.displayProducts(repository.getProducts());
        view.displayActionHistory(
                inventory.getRecentHistory(), inventory.canUndo(), inventory.canRedo());
        refreshDashboard.run();
    }
}
