# Demonstration and test checklist

Run automated checks from the project root:

```powershell
javac -d out src\Main.java src\controller\*.java src\model\*.java src\view\*.java tests\InventoryFeatureChecks.java
java -cp out InventoryFeatureChecks
```

Expected output: `All inventory feature checks passed.`

## GUI demonstration

1. Launch **Launch Home (Skip Login)** for direct access, or **Launch Login Screen** and sign in with `user` / `user123`.
2. **ArrayList:** add products, edit/delete a selected row, search by name or Model No, sort by name/brand/MRP/stock, and filter by category, brand, or low stock.
3. **List/ArrayList categories:** add and search a category, rename it, try a duplicate (including different capitalization), and try deleting a category that still has products. The duplicate and in-use deletion must be rejected.
4. **Stack:** perform three product edits, undo twice, redo once, then make a new edit. The latest values should restore correctly and redo should become unavailable after the new edit.
5. **Queue:** enqueue three orders and verify the oldest is next. Peek without removing it, process orders in FIFO order, and try to reserve more stock than is available.
6. **LinkedList:** create multiple transfers, use Previous/Next, complete one and verify location balances; cancel and remove another pending transfer.
7. Restart the app and confirm products, categories, orders, and transfers remain. Undo/Redo history is session-only.

## Automated coverage

`tests\InventoryFeatureChecks.java` checks seed/catalogue access, product edit undo/redo and redo clearing, sorting/search, category duplicate/in-use rules, multi-line FIFO order stock validation, transfer sequencing and stock conservation, and persistence/reconstruction of the pending FIFO queue.
