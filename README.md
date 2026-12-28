# ShopSphere: Week 1, Products and Stock in the Console

A Java console program that manages a product catalog and tracks stock in memory.
Data is lost when the program exits.

## Features

- Add and list products
- Increase and decrease stock; stock can never go below zero
- List products below a stock threshold
- Invalid input shows an error message and returns to the menu

## Requirements

JDK 11 or newer. No other dependencies.

## Compile and run

From the project root:

```
javac -d out src/com/shopsphere/*.java
java -cp out com.shopsphere.Main
```

If the `*` is not expanded in your Windows terminal, use:

```
javac -d out src/com/shopsphere/Product.java src/com/shopsphere/Inventory.java src/com/shopsphere/Main.java
```

## Structure

| Class | Responsibility |
|---|---|
| `Product` | Product data and the stock rules |
| `Inventory` | Stores, finds and filters products |
| `Main` | Menu, user input and printed output |

## Manual test

1. Add a product with stock 10.
2. Increase its stock by 5. It becomes 15.
3. Decrease its stock by 20. It is rejected and stays 15.
4. Decrease its stock by 15. It becomes 0.
