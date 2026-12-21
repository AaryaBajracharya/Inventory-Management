package model;

import java.io.Serializable;

public final class ProductModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String modelNo;
    private final String name;
    private final String brand;
    private final String category;
    private final String subcategory;
    private final double mrp;
    private final double wholesalePrice;
    private final int stock;
    private final int reorderThreshold;

    public ProductModel(
            int id, String modelNo, String name, String brand, String category,
            String subcategory, double mrp, double wholesalePrice, int stock,
            int reorderThreshold) {
        this.id = id;
        this.modelNo = requireText(modelNo, "Model No");
        this.name = requireText(name, "Product name");
        this.brand = requireText(brand, "Brand");
        this.category = requireText(category, "Category");
        this.subcategory = requireText(subcategory, "Subcategory");
        this.mrp = validatePrice(mrp, "MRP");
        this.wholesalePrice = validatePrice(wholesalePrice, "Wholesale price");
        if (stock < 0 || reorderThreshold < 0) {
            throw new IllegalArgumentException("Stock and reorder threshold cannot be negative.");
        }
        this.stock = stock;
        this.reorderThreshold = reorderThreshold;
    }

    public int getId() { return id; }
    public String getModelNo() { return modelNo; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getCategory() { return category; }
    public String getSubcategory() { return subcategory; }
    public double getMrp() { return mrp; }
    public double getWholesalePrice() { return wholesalePrice; }
    public int getStock() { return stock; }
    public int getReorderThreshold() { return reorderThreshold; }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private static double validatePrice(double price, String fieldName) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException(fieldName + " must be a non-negative number.");
        }
        return price;
    }
}
