package model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** A low-stock alert for one product, with the time the product first became low. */
public final class NotificationModel {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final ProductModel product;
    private final String raisedAt;

    NotificationModel(ProductModel product) {
        this(product, LocalTime.now().format(TIME_FORMAT));
    }

    private NotificationModel(ProductModel product, String raisedAt) {
        this.product = product;
        this.raisedAt = raisedAt;
    }

    /** The same alert showing the product's latest details. */
    NotificationModel withProduct(ProductModel latest) {
        return new NotificationModel(latest, raisedAt);
    }

    public int getProductId() { return product.getId(); }
    public String getProductName() { return product.getName(); }
    public String getModelNo() { return product.getModelNo(); }
    public String getBrand() { return product.getBrand(); }
    public int getStock() { return product.getStock(); }
    public int getReorderThreshold() { return product.getReorderThreshold(); }
    public String getRaisedAt() { return raisedAt; }
    public boolean isOutOfStock() { return product.getStock() == 0; }

    public String getMessage() {
        return String.format("Low stock: %s \u2014 %s (%d left; reorder at %d)",
                getModelNo(), getProductName(), getStock(), getReorderThreshold());
    }
}
