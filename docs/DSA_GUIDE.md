# DSA choices and complexity

The application uses Java collection implementations, as selected for this project. A `List` is an interface; it is not a separate concrete implementation from `ArrayList`.

## Sub-panel navigation — `Deque<Page>` backed by `ArrayDeque`

`NavigationStack` keeps the sub-panels open over the current main page, newest on top. Opening a panel pushes it; **Back** (or Alt+Left), Cancel, and a successful save pop it and uncover the one below. For example, New Purchase Bill → Add Product → Brands unwinds in exactly the reverse order, and each form keeps what was typed in it. When the stack is empty, only the main page shows. Main pages opened from the sidebar replace each other, so they do not use the stack. The stack is session-only.

- Push (open), pop (back), peek (the panel to show): amortized O(1)

## Low-stock notifications — `Queue<NotificationModel>` backed by `ArrayDeque`

`NotificationService` keeps low-stock alerts in a FIFO queue. After every change, the dashboard refresh compares the current low-stock products with a `HashSet` of product IDs that have already raised an alert: a product that has newly reached its reorder threshold is enqueued once. A product can raise a new alert only after it has been restocked above its threshold. Pending alerts for products that were restocked or deleted are dropped from the queue. Alerts that stay pending are updated with the product's current stock by turning the queue once (poll, then offer), which keeps their order. The table under the header's Alerts button shows the queue front-first, one row per alert; "Process next" dequeues the oldest alert and "Process all" drains the queue. The 10 most recently processed alerts are kept in a `LinkedList` and shown below the queue: new ones go in at the head and the oldest drops off the tail, both O(1). Notifications are not persisted; at startup every currently low product is enqueued again.

- Enqueue (offer), dequeue (poll): amortized O(1)
- Duplicate check against the alerted-product set: O(1) on average
- Sync after a change: O(n + q), where n is low-stock products and q is queue size

## Brands — `List<BrandModel>` backed by `ArrayList`

The repository declares brands as `List<BrandModel>` and initializes the collection as an `ArrayList`. Brand names are unique without regard to case. A product can only be assigned an existing brand. A brand in use cannot be deleted; renaming updates the products that refer to it.

- Search / duplicate check: O(c)
- Index access: O(1)
- Append: amortized O(1)
- Remove or insert in the middle: O(c)

## Product catalogue — `ArrayList<ProductModel>`

The active catalogue is an `ArrayList`. The inventory screen supports add, edit, delete, display, search, sorting by name/brand/MRP/stock, and brand/low-stock filters. New products start with 0 stock, and editing a product never changes its stock: stock changes only through purchase bills and sales bills. The cost price before VAT is not entered; it is calculated from the VAT-inclusive cost price (`ProductModel.VAT_RATE`, 13%).

- `get(index)`: O(1)
- Append: amortized O(1)
- Delete in the middle: O(n), due to element shifting
- Sort: O(n log n)

The internal numeric ID remains stable for row actions; the user-entered Model No is the business-facing identifier and is unique.

## Product search — binary search and linear search

`ProductSearch` serves both the Inventory page's search box and the product box on the bill forms.

- **Binary search** (`SortedIndex`) finds exact amounts and dates. One index lists products by MRP and cost price; the other lists them by each day they were bought or sold, taken from the bills. The search halves the sorted list until it reaches the first match, then steps through the equal keys after it: O(log n + k) for k matches.
- **Linear search** finds anything that resembles the typed text. It checks every product for all the typed words, in any order, in its Model No, name and brand: O(n). Binary search cannot do this, because a match can be in the middle of the text and so has no sorted position.

Typed text always gets the linear search; an amount or date also gets the binary search, and its exact matches are listed first. The indexes are sorted once, on the first amount or date search after a change (O(n log n)), and reused until the data changes again.

## Purchase and sales bills — two `ArrayList<BillModel>` lists

Both bill types share one `BillModel` class, tagged with a `Kind` (`PURCHASE` or `SALE`). Purchases and sales are still kept in two separate `ArrayList`s, so each list is searched and keyed on its own.

Each record is identified by its **Bill No**, which is the primary key: it is required and unique within purchases (and separately within sales), compared without regard to case or surrounding spaces. A record also stores the product (ID plus a snapshot of its Model No and name), HS code, quantity, unit cost or unit price, supplier or customer, their PAN No, and date/time. Recording a purchase adds its quantity to the product's stock; recording a sale removes it and is refused if there is not enough stock. Deleting a record reverses its stock change; a purchase cannot be deleted once that stock has been sold. A product with purchase or sale history cannot be deleted. Each panel shows the record count, total units, and total amount.

- Append: amortized O(1)
- Search by Bill No, product, Model No, supplier/customer, PAN No, HS code: O(n)
- Duplicate Bill No check and delete by Bill No: O(n)
- Recent bills (both lists joined, then sorted by date): O(n log n)
- Sales and purchases totals on the Overview: O(n)

## Persistence

The repository serializes products, brands, and purchase and sales bills to `data\inventory-state.bin` using a temporary file followed by an atomic replacement when supported. The sub-panel stack and notification queue are transient.
