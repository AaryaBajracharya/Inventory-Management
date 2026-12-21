package model;

import java.io.Serializable;

public final class CategoryModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;

    public CategoryModel(int id, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
}
