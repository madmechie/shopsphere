package com.shopsphere;

import java.math.BigDecimal;

/**
 * One product in the catalog. It guards its own rules: an existing Product
 * always has a valid id, name, price and a stock quantity of zero or more.
 */
public class Product {

    private final int id;
    private final String name;
    private final BigDecimal price;
    private int stockQuantity;

    public Product(int id, String name, BigDecimal price, int stockQuantity) {
        if (id <= 0) {
            throw new IllegalArgumentException("Product id must be greater than zero.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Initial stock cannot be negative.");
        }
        this.id = id;
        this.name = name.trim();
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public void increaseStock(int amount) {
        requirePositive(amount);
        // Without this check, int overflow would wrap around to a negative stock.
        if (amount > Integer.MAX_VALUE - stockQuantity) {
            throw new IllegalArgumentException("Amount is too large.");
        }
        stockQuantity += amount;
    }

    public void decreaseStock(int amount) {
        requirePositive(amount);
        if (amount > stockQuantity) {
            throw new IllegalArgumentException(
                    "Cannot remove " + amount + " units of " + name
                            + ". Only " + stockQuantity + " in stock.");
        }
        stockQuantity -= amount;
    }

    private void requirePositive(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | %s | Price: %.2f | Stock: %d",
                id, name, price, stockQuantity);
    }
}
