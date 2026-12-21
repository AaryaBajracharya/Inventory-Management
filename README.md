# Inventory Management System

A Java Swing coursework application demonstrating the data structures in the IMS DSA brief.

## Requirements

- JDK 8 or later
- No third-party libraries are required

## Compile and run (Windows PowerShell)

From the project root:

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java
java -cp out Main --skip-login
```

Run `java -cp out Main` to show the login screen first. The sample accounts are:

- `user` / `user123`
- `admin` / `admin123`

In VS Code, choose **Launch Home (Skip Login)** or **Launch Login Screen** from Run and Debug.

The application saves records to `data\inventory-state.bin` relative to the project working directory. Keep this file to retain data between runs. The Undo/Redo stacks are intentionally session-only; the application rebuilds the FIFO order queue from saved pending order records at startup.

## Run the feature checks

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java tests\InventoryFeatureChecks.java
java -cp out InventoryFeatureChecks
```

The checks cover product CRUD and undo/redo, category constraints, FIFO orders and stock validation, transfer navigation and stock movement, and file persistence.

## Structure

- `src\model`: product/category/order/transfer models, repository, and business services.
- `src\controller`: Swing event coordination for products, categories, orders, transfers, and startup.
- `src\view`: Swing screens and input/display components.
- `tests`: dependency-free DSA and persistence smoke checks.
- `docs\DSA_GUIDE.md`: data-structure choices and complexity notes.
- `docs\TEST_CHECKLIST.md`: assessment demonstration steps.

Product stock is total on-hand stock across locations. Completing a transfer changes source and destination balances without changing the product's total stock. Orders are accepted only when their requested quantities are available after pending-order reservations.

## Dashboard totals

- **Total stock**: units on hand across all products. Click the panel to open the Stock tab with every product listed.
- **Credit**: selling value (MRP × quantity) of processed orders.
- **Debit**: wholesale cost of the goods sold in those orders.
- **Profit**: credit minus debit.

Pending orders are not counted until they are processed. Orders saved before costs were recorded use the product's current wholesale price.
