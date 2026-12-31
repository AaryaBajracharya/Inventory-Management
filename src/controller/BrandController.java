package controller;

import java.util.ArrayList;
import java.util.Optional;
import model.CategoryModel;
import model.CategoryService;
import model.InventoryRepository;
import model.InventoryService;
import view.HomeView;

public final class CategoryController {
    private final HomeView view;
    private final InventoryRepository repository;
    private final CategoryService categories;
    private final InventoryService inventory;
    private final Runnable refreshDashboard;

    public CategoryController(
            HomeView view, InventoryRepository repository,
            CategoryService categories, InventoryService inventory, Runnable refreshDashboard) {
        this.view = view;
        this.repository = repository;
        this.categories = categories;
        this.inventory = inventory;
        this.refreshDashboard = refreshDashboard;
        view.setCategoryHandlers(
                this::add, this::rename, this::delete, this::search);
        refresh();
    }

    private void add() {
        Optional<String> name = view.promptCategory("Add Category", "");
        if (!name.isPresent()) return;
        try {
            categories.add(name.get());
            inventory.clearHistoryForExternalChange("a category change");
            view.showStatus("List<Category> (ArrayList): category added.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void rename(int id) {
        CategoryModel category = repository.getCategory(id).orElse(null);
        if (category == null) {
            view.showError("The selected category no longer exists.");
            refresh();
            return;
        }
        Optional<String> name = view.promptCategory("Rename Category", category.getName());
        if (!name.isPresent()) return;
        try {
            categories.rename(id, name.get());
            inventory.clearHistoryForExternalChange("a category change");
            view.showStatus("Category renamed; assigned products were updated.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void delete(int id) {
        CategoryModel category = repository.getCategory(id).orElse(null);
        if (category == null) {
            view.showError("The selected category no longer exists.");
            refresh();
            return;
        }
        if (!view.confirmDeleteCategory(category.getName())) return;
        try {
            categories.delete(id);
            inventory.clearHistoryForExternalChange("a category change");
            view.showStatus("Category removed.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showError(exception.getMessage());
        }
    }

    private void search(String query) {
        ArrayList<CategoryModel> results = repository.searchCategories(query);
        view.displayCategories(results);
        view.showStatus("Category list searched (O(n)); found " + results.size());
    }

    private void refresh() {
        view.displayCategories(repository.getCategories());
        view.displayProducts(repository.getProducts());
        refreshDashboard.run();
    }
}
