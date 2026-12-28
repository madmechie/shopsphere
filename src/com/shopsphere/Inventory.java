package com.shopsphere;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Holds the product catalog in memory. It does no printing or input reading. */
public class Inventory {

    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product product) {
        if (findById(product.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "A product with ID " + product.getId() + " already exists.");
        }
        products.add(product);
    }

    /** Linear search, O(n). Optional makes the caller handle "not found". */
    public Optional<Product> findById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }

    /** Returns a read-only copy so callers cannot add or remove products directly. */
    public List<Product> listProducts() {
        return List.copyOf(products);
    }

    /** Returns every product with stock strictly below the threshold. */
    public List<Product> lowStockAlert(int threshold) {
        List<Product> lowStock = new ArrayList<>();
        for (Product product : products) {
            if (product.getStockQuantity() < threshold) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }
}
