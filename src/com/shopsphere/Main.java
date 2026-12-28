package com.shopsphere;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console menu: reads input, calls the other classes, prints the result. */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Inventory inventory = new Inventory();
    private static final FileStorage storage = new FileStorage(Path.of("data"));
    private static OrderService orderService;
    private static boolean safeToSave = true;

    public static void main(String[] args) {
        System.out.println("=== ShopSphere Inventory ===");
        loadData();
        boolean running = true;

        while (running) {
            printMenu();
            // hasNextLine() is false when input ends (Ctrl+D / Ctrl+Z), so exit cleanly.
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        addProduct();
                        break;
                    case "2":
                        printProducts(inventory.listProducts(), "No products yet.");
                        break;
                    case "3":
                        increaseStock();
                        break;
                    case "4":
                        decreaseStock();
                        break;
                    case "5":
                        running = false;
                        break;
                    case "6":
                        showLowStock();
                        break;
                    case "7":
                        placeOrder();
                        break;
                    case "8":
                        printOrderHistory();
                        break;
                    case "9":
                        cancelOrder();
                        break;
                    case "10":
                        completeOrder();
                        break;
                    default:
                        System.out.println("Error: Choose a number from 1 to 10.");
                }
            } catch (IllegalArgumentException e) {
                // Broken business rules and badly typed numbers both arrive here.
                System.out.println("Error: " + e.getMessage());
            }
        }
        saveData();
        System.out.println("Goodbye!");
    }

    private static void loadData() {
        List<Order> orders = new ArrayList<>();
        try {
            for (Product product : storage.loadProducts()) {
                inventory.addProduct(product);
            }
        } catch (IOException e) {
            System.out.println("Could not read saved products (" + e.getMessage()
                    + "). Starting with an empty catalog.");
            try {
                storage.backUpProducts();
            } catch (IOException backupError) {
                stopSaving();
            }
        }
        try {
            orders = storage.loadOrders();
        } catch (IOException e) {
            System.out.println("Could not read saved orders (" + e.getMessage()
                    + "). Starting with an empty order history.");
            try {
                storage.backUpOrders();
            } catch (IOException backupError) {
                stopSaving();
            }
        }
        orderService = new OrderService(inventory, orders);
    }

    // If a damaged file could not be set aside, saving would destroy its data.
    private static void stopSaving() {
        safeToSave = false;
        System.out.println("Warning: the damaged file could not be backed up, "
                + "so changes will not be saved this time.");
    }

    private static void saveData() {
        if (!safeToSave) {
            System.out.println("Changes were not saved.");
            return;
        }
        try {
            storage.saveProducts(inventory.listProducts());
            storage.saveOrders(orderService.listOrders());
            System.out.println("Data saved.");
        } catch (IOException e) {
            System.out.println("Error: Could not save data (" + e.getMessage() + ").");
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) Add product");
        System.out.println("2) List products");
        System.out.println("3) Increase stock");
        System.out.println("4) Decrease stock");
        System.out.println("5) Exit");
        System.out.println("6) Low stock alert");
        System.out.println("7) Place order");
        System.out.println("8) View order history");
        System.out.println("9) Cancel order");
        System.out.println("10) Complete order");
        System.out.print("Choose an option: ");
    }

    private static void addProduct() {
        int id = readInt("Product ID: ");
        String name = readLine("Name: ");
        BigDecimal price = readPrice("Price: ");
        int stock = readInt("Initial stock: ");

        Product product = new Product(id, name, price, stock);
        inventory.addProduct(product);
        System.out.println("Added: " + product);
    }

    private static void increaseStock() {
        Product product = readExistingProduct();
        product.increaseStock(readInt("Amount to add: "));
        System.out.println("Updated: " + product);
    }

    private static void decreaseStock() {
        Product product = readExistingProduct();
        product.decreaseStock(readInt("Amount to remove: "));
        System.out.println("Updated: " + product);
    }

    private static void showLowStock() {
        int threshold = readInt("Show products with stock below: ");
        printProducts(inventory.lowStockAlert(threshold), "No products below " + threshold + ".");
    }

    private static void placeOrder() {
        List<OrderItem> items = new ArrayList<>();
        while (true) {
            String input = readLine("Product ID (press Enter to finish): ");
            if (input.isEmpty()) {
                break;
            }
            int productId = parseInt(input);
            items.add(orderService.createItem(productId, readInt("Quantity: ")));
        }
        Order order = orderService.placeOrder(items);
        System.out.println("Order placed.");
        printOrder(order);
    }

    private static void cancelOrder() {
        Order order = orderService.cancelOrder(readInt("Order ID: "));
        System.out.println("Order " + order.getId() + " cancelled. Stock restored.");
    }

    private static void completeOrder() {
        Order order = orderService.completeOrder(readInt("Order ID: "));
        System.out.println("Order " + order.getId() + " completed.");
    }

    private static void printOrderHistory() {
        List<Order> orders = orderService.listOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        for (Order order : orders) {
            printOrder(order);
        }
    }

    private static void printOrder(Order order) {
        System.out.println(String.format("Order %d | %s | Total: %.2f",
                order.getId(), order.getStatus(), order.getTotal()));
        for (OrderItem item : order.getItems()) {
            String name = inventory.findById(item.getProductId())
                    .map(Product::getName)
                    .orElse("Unknown product");
            System.out.println(String.format("  - %s (ID %d) x %d at %.2f",
                    name, item.getProductId(), item.getQuantity(), item.getPriceAtPurchase()));
        }
    }

    private static void printProducts(List<Product> products, String emptyMessage) {
        if (products.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static Product readExistingProduct() {
        int id = readInt("Product ID: ");
        Optional<Product> product = inventory.findById(id);
        if (product.isEmpty()) {
            throw new IllegalArgumentException("No product found with ID " + id + ".");
        }
        return product.get();
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    // Reads a whole line and parses it. scanner.nextInt() would leave the newline
    // behind, and the next nextLine() call would then return an empty string.
    private static int readInt(String prompt) {
        return parseInt(readLine(prompt));
    }

    private static int parseInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + input + "' is not a valid whole number.");
        }
    }

    private static BigDecimal readPrice(String prompt) {
        String input = readLine(prompt);
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + input + "' is not a valid price.");
        }
    }
}
