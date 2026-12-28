package com.shopsphere;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Places, completes and cancels orders, and keeps stock in step with them. */
public class OrderService {

    private final Inventory inventory;
    private final List<Order> orders;

    public OrderService(Inventory inventory, List<Order> existingOrders) {
        this.inventory = inventory;
        this.orders = new ArrayList<>(existingOrders);
    }

    /** Builds an order item using the product's current price. */
    public OrderItem createItem(int productId, int quantity) {
        return new OrderItem(productId, quantity, requireProduct(productId).getPrice());
    }

    /**
     * All or nothing: every product is checked before any stock changes, so a
     * rejected order leaves the inventory exactly as it was.
     */
    public Order placeOrder(List<OrderItem> items) {
        Order order = new Order(nextOrderId(), OrderStatus.PENDING, items);

        for (Map.Entry<Integer, Long> entry : totalQuantities(items).entrySet()) {
            Product product = requireProduct(entry.getKey());
            if (entry.getValue() > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "Order rejected. Not enough stock for " + product.getName()
                                + ": requested " + entry.getValue()
                                + ", available " + product.getStockQuantity() + ".");
            }
        }

        for (OrderItem item : items) {
            requireProduct(item.getProductId()).decreaseStock(item.getQuantity());
        }
        orders.add(order);
        return order;
    }

    /** Restores the stock of a pending order and marks it CANCELLED. */
    public Order cancelOrder(int orderId) {
        Order order = requireOrder(orderId);
        order.requirePending();

        for (Map.Entry<Integer, Long> entry : totalQuantities(order.getItems()).entrySet()) {
            Product product = requireProduct(entry.getKey());
            if (entry.getValue() > Integer.MAX_VALUE - product.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "Cannot restore stock for " + product.getName() + ": amount is too large.");
            }
        }

        for (OrderItem item : order.getItems()) {
            requireProduct(item.getProductId()).increaseStock(item.getQuantity());
        }
        order.cancel();
        return order;
    }

    public Order completeOrder(int orderId) {
        Order order = requireOrder(orderId);
        order.complete();
        return order;
    }

    public List<Order> listOrders() {
        return List.copyOf(orders);
    }

    /**
     * Adds up quantities per product. Without this, two lines of 6 units would
     * each pass a check against a stock of 10. long avoids int overflow.
     */
    private Map<Integer, Long> totalQuantities(List<OrderItem> items) {
        Map<Integer, Long> totals = new LinkedHashMap<>();
        for (OrderItem item : items) {
            totals.merge(item.getProductId(), (long) item.getQuantity(), Long::sum);
        }
        return totals;
    }

    private int nextOrderId() {
        int highest = 0;
        for (Order order : orders) {
            highest = Math.max(highest, order.getId());
        }
        return highest + 1;
    }

    private Product requireProduct(int productId) {
        return inventory.findById(productId).orElseThrow(
                () -> new IllegalArgumentException("No product found with ID " + productId + "."));
    }

    private Order requireOrder(int orderId) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        throw new IllegalArgumentException("No order found with ID " + orderId + ".");
    }
}
