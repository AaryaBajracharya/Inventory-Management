package model;

import java.io.Serializable;

public final class OrderItemModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int productId;
    private final String productName;
    private final int quantity;
    private final double unitPrice;
    // Null for orders saved before costs were recorded.
    private final Double unitCost;

    public OrderItemModel(
            int productId, String productName, int quantity, double unitPrice, double unitCost) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.unitCost = unitCost;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getUnitCostOr(double fallback) { return unitCost == null ? fallback : unitCost; }
}
