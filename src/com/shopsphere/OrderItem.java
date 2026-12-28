package com.shopsphere;

import java.math.BigDecimal;

/**
 * One line of an order. It keeps the price at the time of purchase, so a later
 * price change does not alter old orders.
 */
public class OrderItem {

    private final int productId;
    private final int quantity;
    private final BigDecimal priceAtPurchase;

    public OrderItem(int productId, int quantity, BigDecimal priceAtPurchase) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product id must be greater than zero.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (priceAtPurchase == null || priceAtPurchase.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.productId = productId;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    public BigDecimal getSubtotal() {
        return priceAtPurchase.multiply(BigDecimal.valueOf(quantity));
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPriceAtPurchase() {
        return priceAtPurchase;
    }
}
