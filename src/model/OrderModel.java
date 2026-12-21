package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public final class OrderModel implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { PENDING, PROCESSED }

    private final int id;
    private final String customer;
    private final ArrayList<OrderItemModel> items;
    private final LocalDateTime submittedAt;
    private final Status status;

    public OrderModel(
            int id, String customer, ArrayList<OrderItemModel> items,
            LocalDateTime submittedAt, Status status) {
        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.submittedAt = submittedAt;
        this.status = status;
    }

    public OrderModel withStatus(Status newStatus) {
        return new OrderModel(id, customer, items, submittedAt, newStatus);
    }

    public int getId() { return id; }
    public String getCustomer() { return customer; }
    public ArrayList<OrderItemModel> getItems() { return new ArrayList<>(items); }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public Status getStatus() { return status; }
}
