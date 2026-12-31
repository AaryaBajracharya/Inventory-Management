package model;

import java.io.Serializable;

/** A product in the catalogue. It never changes: the with... methods return updated copies. */
public final class ProductModel implements Serializable {
    private static final long serialVersionUID = 1L;

    /** VAT included in the cost price; used to work out the cost price before VAT. */
    public static final double VAT_RATE = 0.13;

    private final int id;
    private final String modelNo;
    private final String name;
    private final String brand;
    private final double mrp;
    private final double costPrice;
    private final int stock;
    private final int reorderThreshold;

    public ProductModel(
            int id, String modelNo, String name, String brand,
            double mrp, double costPrice, int stock,
            int reorderThreshold) {
        this.id = id;
        this.modelNo = Validation.requireText(modelNo, "Model No");
        this.name = Validation.requireText(name, "Product name");
        this.brand = Validation.requireText(brand, "Brand");
        this.mrp = Validation.requireNonNegative(mrp, "MRP");
        this.costPrice = Validation.requireNonNegative(costPrice, "Cost price");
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
    public double getMrp() { return mrp; }
    public double getCostPrice() { return costPrice; }
    public double getCostPriceBeforeVat() { return costBeforeVat(costPrice); }
    public int getStock() { return stock; }
    public int getReorderThreshold() { return reorderThreshold; }

    /** A copy of this product with a different stock level. */
    public ProductModel withStock(int newStock) {
        return new ProductModel(id, modelNo, name, brand, mrp, costPrice, newStock, reorderThreshold);
    }

    /** A copy of this product assigned to a different brand. */
    public ProductModel withBrand(String newBrand) {
        return new ProductModel(id, modelNo, name, newBrand, mrp, costPrice, stock, reorderThreshold);
    }

    public boolean isLowStock() { return stock <= reorderThreshold; }

    /** Removes VAT from a VAT-inclusive cost, rounded to 2 decimal places. */
    public static double costBeforeVat(double costPrice) {
        return Math.round(costPrice / (1 + VAT_RATE) * 100) / 100.0;
    }
}
