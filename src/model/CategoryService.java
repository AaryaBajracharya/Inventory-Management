package model;

public final class CategoryService {
    private final InventoryRepository repository;

    public CategoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public void add(String name) { repository.addCategory(name); }
    public void rename(int id, String name) { repository.renameCategory(id, name); }
    public boolean delete(int id) { return repository.deleteCategory(id); }
}
