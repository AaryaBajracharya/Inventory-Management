# Inventory Management System

A Java Swing coursework application demonstrating the data structures in the IMS DSA brief.

## Requirements

- JDK 8 or later
- No third-party libraries are required

## Build with Apache Ant

Install [Apache Ant](https://ant.apache.org/bindownload.cgi) 1.10 or later and put its `bin` folder on your `PATH`. From the project root:

| Command | What it does |
| --- | --- |
| `ant` | Compiles the app and builds `dist\InventoryManagement.jar` |
| `ant run` | Runs the app from the login screen |
| `ant run-home` | Runs the app, skipping login |
| `ant test` | Runs the feature checks |
| `ant clean` | Deletes the `build` and `dist` folders |

Start the jar from the project root so it finds the `data` folder: `java -jar dist\InventoryManagement.jar`

## Compile and run without Ant (Windows PowerShell)

From the project root:

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java src\view\theme\*.java src\view\components\*.java
java -cp out Main --skip-login
```

Run `java -cp out Main` to show the login screen first; it needs a `.env` file (see below).

In VS Code, choose **Launch Home (Skip Login)** or **Launch Login Screen** from Run and Debug.

The application saves records to `data\inventory-state.bin` relative to the project working directory. Keep this file to retain data between runs. The sub-panel stack and low-stock notification queue are intentionally session-only; at startup every product that is currently low raises a fresh notification.

## Sign-in accounts

There are two accounts, `user` and `admin`. Their passwords are read from a `.env` file in the project root, which Git ignores. To set it up, copy `.env.example` to `.env` and fill in `USER_PASSWORD` and `ADMIN_PASSWORD`.

## Run the feature checks

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java src\view\theme\*.java src\view\components\*.java tests\InventoryFeatureChecks.java
java -cp out InventoryFeatureChecks
```

The checks cover products, brand constraints, stock changes from bills, the notification queue, page history, and file persistence.

## Structure

The code follows MVC, with one class per file:

- `src\model`: the data and business rules. `InventoryRepository` holds all data, `FileStorage` saves and loads it, `NotificationService` is the low-stock queue, `NavigationStack` holds the open sub-panels, `ProductSearch` finds products (using `SortedIndex` for binary search), `ProductInput` carries the details entered for a product, and the `...Model` classes are the records.
- `src\view`: the Swing screens. `HomeView` is the main window and moves between pages. Table pages (`InventoryView`, `BrandsView`, `BillsView`) extend `TablePage`; form pages (`ProductFormView`, `BillFormView`) extend `FormPage`. `BillInput` carries what the user typed in a bill to its controller.
- `src\view\components`: the reusable pieces the screens are built from, such as `TablePage`, `FormPage`, `PanelOverlay` and `Dialogs`.
- `src\view\theme`: `UiTheme`, which holds the shared styling.
- `src\controller`: one controller per page. They extend `PageController`, which shows errors and refreshes the screens after a change. `InventoryController` creates them all.

A click travels one way: the view calls its `Actions` interface, the controller implements it and updates the repository, then the controller tells the view what to display.

- `tests`: dependency-free DSA and persistence smoke checks.
- `docs\DSA_GUIDE.md`: data-structure choices and complexity notes.
- `docs\TEST_CHECKLIST.md`: assessment demonstration steps.

Each product has one stock figure: purchase bills add to it and sales bills take from it.

## Pages and sub-panels

Adding or editing a product, managing brands, adding stock (a purchase bill), and creating a sales bill each open as a smaller panel over the darkened page. **Back** on the panel (or Alt+Left) returns to the panel below it using a stack, and closing the last one returns to the page. The sidebar cannot be used while a panel is open. On the Inventory page, select a product and click **+ Add stock** to start a purchase bill for it.

## Searching for products

Type in the search box on the Inventory page, or in the **Product** box on a purchase or sales bill:

- part of a name, Model No or brand, in any order (linear search)
- an exact price, matched against the MRP and cost price (binary search)
- a date as `yyyy-mm-dd`, which finds products bought or sold that day (binary search)

On a bill, pick a match from the list, or press Enter to take the first one.

## Dashboard

- **Total stock**: units on hand across all products. Click it to open the Inventory page with every product listed.
- **Products** and **Low stock**: how many products there are, and how many are at or below their reorder threshold. Click **Low stock** to open the Inventory page filtered to those products.
- **Sales** and **Purchases**: the total amount of all sales bills (money in) and all purchase bills (money out).
- **Recent bills** (at the bottom): the 10 latest purchase and sales bills, newest first.

## Notifications

The **Alerts** button in the header shows how many low-stock notifications are waiting. Click it to darken the window and see them in a table (click it again, click the dark area, or press Escape to close), oldest first, marked "Out of stock" or "Low stock". **Process next** dequeues the oldest notification and **Process all** clears the queue; processed ones are listed below them, marked "Processed".

