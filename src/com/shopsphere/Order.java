package com.shopsphere;

import java.math.BigDecimal;
import java.util.List;

/** An order has a status and one or more items (composition). */
public class Order {

    private final int id;
    private final List<OrderItem> items;
    private OrderStatus status;

    public Order(int id, OrderStatus status, List<OrderItem> items) {
        if (id <= 0) {
            throw new IllegalArgumentException("Order id must be greater than zero.");
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item.");
        }
        this.id = id;
        this.status = status;
        this.items = List.copyOf(items);
    }

    public void complete() {
        requirePending();
        status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        requirePending();
        status = OrderStatus.CANCELLED;
    }

    /** Only a pending order can change status, so stock is never restored twice. */
    public void requirePending() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Order " + id + " is already " + status + ".");
        }
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
