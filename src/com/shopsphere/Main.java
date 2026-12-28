package com.shopsphere;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console menu: reads input, calls Inventory and Product, prints the result. */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Inventory inventory = new Inventory();

    public static void main(String[] args) {
        System.out.println("=== ShopSphere Inventory ===");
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
                    default:
                        System.out.println("Error: Choose a number from 1 to 6.");
                }
            } catch (IllegalArgumentException e) {
                // Broken business rules and badly typed numbers both arrive here.
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1) Add product");
        System.out.println("2) List products");
        System.out.println("3) Increase stock");
        System.out.println("4) Decrease stock");
        System.out.println("5) Exit");
        System.out.println("6) Low stock alert");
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
        String input = readLine(prompt);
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
