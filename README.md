# ShopSphere: E-Commerce and Inventory Console App

A Java console program that manages products, stock and customer orders.
Data is saved to text files, so it is still there after a restart.

## Features

- Add and list products, change stock, and list products that are low on stock
- Place an order with one or more items; stock is reduced automatically
- Reject the whole order if any item does not have enough stock
- View order history, complete an order, or cancel a pending order and restore its stock
- Load data on startup and save it on exit

## Requirements

JDK 11 or newer. No other dependencies.

## Compile and run

From the project root:

```
javac -d out src/com/shopsphere/*.java
java -cp out com.shopsphere.Main
```

Choose `5) Exit` to save. Closing the window or pressing Ctrl+C does not save.

## Structure

| Class | Responsibility |
|---|---|
| `Product` | Product data and the stock rules |
| `Inventory` | Stores, finds and filters products |
| `OrderItem` | One product line, with its price at the time of purchase |
| `Order` | A list of items and a status |
| `OrderStatus` | `PENDING`, `COMPLETED`, `CANCELLED` |
| `OrderService` | Places, completes and cancels orders |
| `FileStorage` | Reads and writes the data files |
| `Main` | Menu, user input and printed output |

## Data files

Created in `data/` when you exit:

```
products.txt   id,name,price,stock
orders.txt     id,status,productId:quantity:price;productId:quantity:price
```

A missing file means an empty start. A corrupted file is renamed to
`<file>.corrupt-<time>` before the program starts empty, so nothing is overwritten.

## Manual test

1. Add two products with stock 10 and 5.
2. Order 3 of the first and 2 of the second. Stock becomes 7 and 3.
3. Order 1 of the first and 50 of the second. The order is rejected and stock stays 7 and 3.
4. Exit and restart. The products and the order are still there.
5. Cancel the order. Stock returns to 10 and 5.
