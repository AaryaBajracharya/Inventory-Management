# DSA choices and complexity

The application uses Java collection implementations, as selected for this project. A `List` is an interface; it is not a separate concrete implementation from `ArrayList`.

## Undo and redo — `Deque<InventoryAction>` backed by `ArrayDeque`

`InventoryService` uses two deques as stacks. Product additions, edits, and deletions store immutable before/after `ProductModel` snapshots. Undo pops the newest change and applies its inverse; redo reapplies it. A new product change clears redo. Changes to categories, orders, or transfers clear both stacks because those operations can affect a product snapshot's validity. Undo/redo is intentionally not persisted.

- Push, pop, peek: amortized O(1)
- The visible history is capped at the most recent 8 entries.

## Order processing — `ArrayDeque<OrderModel>`

`InventoryRepository` enqueues orders at the rear and processes from the front. Orders may contain multiple product lines. Stock is reserved when an order is accepted, validated again when processing, and reduced only after all lines pass stock checks. The saved file stores pending order records in an `ArrayList`; startup reconstructs the in-memory `ArrayDeque` in FIFO order.

- Enqueue, peek, dequeue: amortized O(1)
- Checking reservations iterates through pending orders and is O(q), where q is queue size.

## Categories — `List<CategoryModel>` backed by `ArrayList`

The repository declares categories as `List<CategoryModel>` and initializes the collection as an `ArrayList`. Category names are unique without regard to case. A category in use cannot be deleted; renaming updates the products that refer to it.

- Search / duplicate check: O(c)
- Index access: O(1)
- Append: amortized O(1)
- Remove or insert in the middle: O(c)

## Product catalogue — `ArrayList<ProductModel>`

The active catalogue is an `ArrayList`. The inventory screen supports add, edit, delete, display, name/model-number search, sorting by name/brand/MRP/stock, and category/brand/low-stock filters.

- `get(index)`: O(1)
- Search by model number/name: O(n)
- Append: amortized O(1)
- Delete in the middle: O(n), due to element shifting
- Sort: O(n log n)

The internal numeric ID remains stable for row actions; the user-entered Model No is the business-facing identifier and is unique.

## Stock-transfer sequence — `LinkedList<StockTransferModel>`

Transfer records are stored in a `LinkedList`; the UI supports creating, completing, cancelling, removing cancelled records, and navigating previous/next. A completed transfer moves quantity from one location to another and preserves total stock. Historical transfers prevent physical deletion of their product.

- Append at the end: O(1)
- Finding a transfer by ID or index: O(n)
- Removal by ID: O(n) to find, then O(1) to unlink
- Previous/next UI navigation uses the current sequence index; locating that index in the linked list is O(n).

## Persistence

The repository serializes products, categories, orders, location balances, and transfer records to `data\inventory-state.bin` using a temporary file followed by an atomic replacement when supported. The undo/redo stacks are transient; the pending queue is rebuilt from the stored order records when the repository opens.
