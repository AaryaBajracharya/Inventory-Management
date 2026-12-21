package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public final class StockTransferModel implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { PENDING, COMPLETED, CANCELLED }

    private final int id;
    private final int productId;
    private final String productName;
    private final int quantity;
    private final String source;
    private final String destination;
    private final LocalDateTime createdAt;
    private final Status status;

    public StockTransferModel(
            int id, int productId, String productName, int quantity,
            String source, String destination, LocalDateTime createdAt, Status status) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.source = source;
        this.destination = destination;
        this.createdAt = createdAt;
        this.status = status;
    }

    public StockTransferModel withStatus(Status newStatus) {
        return new StockTransferModel(
                id, productId, productName, quantity, source, destination, createdAt, newStatus);
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Status getStatus() { return status; }
}
