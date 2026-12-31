# Demonstration and test checklist

Run automated checks from the project root:

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java src\view\theme\*.java src\view\components\*.java tests\InventoryFeatureChecks.java
java -cp out InventoryFeatureChecks
```

Expected output: `All inventory feature checks passed.`

## GUI demonstration

1. Launch **Launch Home (Skip Login)** for direct access, or **Launch Login Screen** and sign in as `user` with the password you set up for `.env` (see README.md).
2. **ArrayList:** add products (they start at 0 stock and the cost price before VAT fills in from the cost price), edit/delete a selected row, search by part of a name, Model No or brand (linear search) and by an exact price or a date bought or sold as yyyy-mm-dd (binary search), sort by name/brand/MRP/stock, and filter by brand or low stock.
3. **List/ArrayList brands:** on the Inventory page, click "Brands" and add a brand, then try a duplicate (including different capitalization). The duplicate must be rejected, and the new brand must appear in the product form's Brand list. Select it and click **Delete** to remove it; deleting a brand that still has products must be rejected.
4. **Stack (sub-panels):** open Purchase Bill, "+ Create purchase bill", "+ New product", then "+ New brand". Press **Back** repeatedly: the panels must return in reverse order with typed values kept, and the darkening must disappear after the last one. The sidebar must not respond while a panel is open.
5. **Queue:** record sales (or raise the reorder threshold) for three products so their stock is at or below their reorder threshold, one after another. Verify the Alerts button shows the count, that clicking it darkens the window, that clicking it again closes the table, and that the table lists them oldest first, each on its own row (marked "Out of stock" or "Low stock"). Then use **Process next** to dequeue them in FIFO order. Record a purchase that restocks one above its threshold and confirm its pending notification disappears.
6. **Purchase/Sales bills:** record a purchase and confirm the product's stock rises by its quantity; record a sale and confirm stock falls. Try selling more than is in stock (must be rejected). Delete the sale and confirm stock is restored. Try reusing a Bill No (also with different capitalization) — it must be rejected. On a new bill, type part of a name, a price, or a date in the Product box: matching products must drop down, and Enter must pick the first. Saving without picking one must be rejected. Check the totals row and search by Bill No, supplier/customer, PAN No, or HS code.
7. **Overview:** click **Total stock** (Inventory must list every product), then **Low stock** (Inventory must list only low-stock products, with "Low stock only" ticked). Record a purchase and a sale: Purchases must rise by the purchase total and Sales by the sale total, and both bills must appear at the top of **Recent bills** at the bottom of the page.
8. Restart the app and confirm products, brands, and purchase and sales bills remain. Processed notifications are session-only.

## Automated coverage

`tests\InventoryFeatureChecks.java` checks seed/catalogue access, product edits, sorting/search, brand duplicate/in-use rules, stock changes from purchase and sales bills, the notification queue, the navigation stack, and persistence.
