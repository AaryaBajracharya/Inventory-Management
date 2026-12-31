package model;

/** The product details a user can enter; the ID and stock are managed by the repository. */
public final class ProductInput {
    public final String modelNo;
    public final String name;
    public final String brand;
    public final double mrp;
    public final double costPrice;
    public final int reorderThreshold;

    public ProductInput(String modelNo, String name, String brand,
            double mrp, double costPrice, int reorderThreshold) {
        this.modelNo = modelNo;
        this.name = name;
        this.brand = brand;
        this.mrp = mrp;
        this.costPrice = costPrice;
        this.reorderThreshold = reorderThreshold;
    }
}
