package model;

public final class InventoryAction {
    public enum Type { ADD, UPDATE, DELETE }

    private final Type type;
    private final ProductModel before;
    private final ProductModel after;
    private final String description;

    public InventoryAction(Type type, ProductModel before, ProductModel after, String description) {
        this.type = type;
        this.before = before;
        this.after = after;
        this.description = description;
    }

    public Type getType() { return type; }
    public ProductModel getBefore() { return before; }
    public ProductModel getAfter() { return after; }
    public String getDescription() { return description; }
}
