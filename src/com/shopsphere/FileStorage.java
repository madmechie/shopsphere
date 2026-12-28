package com.shopsphere;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Saves and loads data as text lines.
 * Product: id,name,price,stock
 * Order:   id,status,productId:quantity:price;productId:quantity:price
 */
public class FileStorage {

    private final Path productsFile;
    private final Path ordersFile;

    public FileStorage(Path folder) {
        this.productsFile = folder.resolve("products.txt");
        this.ordersFile = folder.resolve("orders.txt");
    }

    public void saveProducts(List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Product p : products) {
            lines.add(p.getId() + "," + p.getName() + ","
                    + p.getPrice().toPlainString() + "," + p.getStockQuantity());
        }
        writeLines(productsFile, lines);
    }

    public void saveOrders(List<Order> orders) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Order order : orders) {
            List<String> items = new ArrayList<>();
            for (OrderItem item : order.getItems()) {
                items.add(item.getProductId() + ":" + item.getQuantity() + ":"
                        + item.getPriceAtPurchase().toPlainString());
            }
            lines.add(order.getId() + "," + order.getStatus().name() + ","
                    + String.join(";", items));
        }
        writeLines(ordersFile, lines);
    }

    /** Returns an empty list if the file does not exist. Throws if it is corrupted. */
    public List<Product> loadProducts() throws IOException {
        List<Product> products = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        for (String line : readLines(productsFile)) {
            try {
                Product product = parseProduct(line);
                requireNewId(ids, product.getId());
                products.add(product);
            } catch (IllegalArgumentException e) {
                throw new IOException("bad line \"" + line + "\"", e);
            }
        }
        return products;
    }

    /** Returns an empty list if the file does not exist. Throws if it is corrupted. */
    public List<Order> loadOrders() throws IOException {
        List<Order> orders = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        for (String line : readLines(ordersFile)) {
            try {
                Order order = parseOrder(line);
                requireNewId(ids, order.getId());
                orders.add(order);
            } catch (IllegalArgumentException e) {
                throw new IOException("bad line \"" + line + "\"", e);
            }
        }
        return orders;
    }

    /** Renames a corrupted file so the next save does not overwrite its data. */
    public void backUpProducts() throws IOException {
        backUp(productsFile);
    }

    public void backUpOrders() throws IOException {
        backUp(ordersFile);
    }

    // The name may contain commas, so take the id from the left and the price
    // and stock from the right. Whatever remains in the middle is the name.
    private Product parseProduct(String line) {
        int first = line.indexOf(',');
        int last = line.lastIndexOf(',');
        int secondLast = line.lastIndexOf(',', last - 1);
        if (first < 0 || secondLast <= first) {
            throw new IllegalArgumentException("Expected id,name,price,stock.");
        }
        return new Product(
                Integer.parseInt(line.substring(0, first)),
                line.substring(first + 1, secondLast),
                new BigDecimal(line.substring(secondLast + 1, last)),
                Integer.parseInt(line.substring(last + 1)));
    }

    private Order parseOrder(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected id,status,items.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (String text : parts[2].split(";", -1)) {
            String[] fields = text.split(":", -1);
            if (fields.length != 3) {
                throw new IllegalArgumentException("Expected productId:quantity:price.");
            }
            items.add(new OrderItem(Integer.parseInt(fields[0]),
                    Integer.parseInt(fields[1]), new BigDecimal(fields[2])));
        }
        return new Order(Integer.parseInt(parts[0]), OrderStatus.valueOf(parts[1]), items);
    }

    private void requireNewId(Set<Integer> ids, int id) {
        if (!ids.add(id)) {
            throw new IllegalArgumentException("Duplicate id " + id + ".");
        }
    }

    private List<String> readLines(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        if (Files.notExists(file)) {
            return lines;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    // Writes to a temporary file first. If writing fails halfway, the old file
    // is still complete.
    private void writeLines(Path file, List<String> lines) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private void backUp(Path file) throws IOException {
        Path backup = file.resolveSibling(
                file.getFileName() + ".corrupt-" + System.currentTimeMillis());
        Files.move(file, backup);
    }
}
