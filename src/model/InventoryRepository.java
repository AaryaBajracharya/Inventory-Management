package model;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import model.BillModel.Kind;

/** Holds all the inventory data, applies the business rules, and saves after every change. */
public final class InventoryRepository {
    private final FileStorage storage;
    private final State state;
    /** Built when first needed after a change; null if the data has changed since. */
    private ProductSearch productSearch;

    public InventoryRepository(Path storageFile) throws IOException {
        storage = new FileStorage(storageFile);
        if (storage.exists()) {
            state = storage.load(State.class);
        } else {
            state = createInitialState();
            save();
        }
    }

    // ----- Products -----

    public ArrayList<ProductModel> getProducts() {
        return new ArrayList<>(state.products);
    }

    public Optional<ProductModel> getProduct(int id) {
        return findFirst(state.products, product -> product.getId() == id);
    }

    public ProductModel addProduct(ProductInput input) {
        ensureUniqueModelNo(input.modelNo, 0);
        ensureBrandExists(input.brand);
        // New products start with no stock; stock arrives through purchase bills.
        ProductModel product = createProduct(state.nextProductId++, input, 0);
        state.products.add(product);
        save();
        return product;
    }

    public boolean updateProduct(int id, ProductInput input) {
        Optional<ProductModel> existing = getProduct(id);
        if (!existing.isPresent()) {
            return false;
        }
        ensureUniqueModelNo(input.modelNo, id);
        ensureBrandExists(input.brand);
        // Editing never changes stock; only purchases and sales do.
        replaceProduct(createProduct(id, input, existing.get().getStock()));
        save();
        return true;
    }

    public boolean deleteProduct(int id) {
        ProductModel product = getProduct(id).orElse(null);
        if (product == null) {
            return false;
        }
        if (isProductReferenced(id)) {
            throw new IllegalArgumentException(
                    "This product has purchase or sale history and cannot be deleted.");
        }
        state.products.remove(product);
        save();
        return true;
    }

    /** Finds products by amount, date bought or sold, or text; see {@link ProductSearch}. */
    public ArrayList<ProductModel> searchProducts(String query) {
        if (productSearch == null) {
            ArrayList<BillModel> bills = new ArrayList<>(state.purchases);
            bills.addAll(state.sales);
            productSearch = new ProductSearch(getProducts(), bills);
        }
        return productSearch.search(query);
    }

    public ArrayList<ProductModel> getProductsSorted(String field, boolean ascending) {
        Comparator<ProductModel> comparator = productComparator(field);
        ArrayList<ProductModel> sorted = getProducts();
        sorted.sort(ascending ? comparator : comparator.reversed());
        return sorted;
    }

    public ArrayList<ProductModel> filterProducts(String brand, boolean lowStockOnly) {
        String brandFilter = Validation.trimOrEmpty(brand);
        return filter(state.products, product ->
                (brandFilter.isEmpty() || product.getBrand().equalsIgnoreCase(brandFilter))
                        && (!lowStockOnly || product.isLowStock()));
    }

    public ArrayList<ProductModel> getLowStockProducts() {
        return filterProducts("", true);
    }

    /** Total units on hand across every product in the catalogue. */
    public long getTotalStock() {
        return state.products.stream().mapToLong(ProductModel::getStock).sum();
    }

    // ----- Brands -----

    public ArrayList<BrandModel> getBrands() {
        return new ArrayList<>(state.brands);
    }

    public Optional<BrandModel> getBrand(int id) {
        return findFirst(state.brands, brand -> brand.getId() == id);
    }

    public void addBrand(String name) {
        ensureUniqueBrandName(name, 0);
        state.brands.add(new BrandModel(state.nextBrandId++, name));
        save();
    }

    public void renameBrand(int id, String newName) {
        ensureUniqueBrandName(newName, id);
        BrandModel brand = getBrand(id).orElseThrow(
                () -> new IllegalArgumentException("Brand no longer exists."));
        BrandModel renamed = new BrandModel(id, newName);
        state.brands.set(state.brands.indexOf(brand), renamed);
        state.products.replaceAll(product ->
                hasBrand(product, brand) ? product.withBrand(renamed.getName()) : product);
        save();
    }

    public boolean deleteBrand(int id) {
        BrandModel brand = getBrand(id).orElse(null);
        if (brand == null) {
            return false;
        }
        if (state.products.stream().anyMatch(product -> hasBrand(product, brand))) {
            throw new IllegalArgumentException("Reassign this brand's products before deleting it.");
        }
        state.brands.remove(brand);
        save();
        return true;
    }

    public ArrayList<BrandModel> searchBrands(String query) {
        String text = normalise(query);
        return filter(state.brands, brand -> contains(text, brand.getName()));
    }

    // ----- Bills -----

    public ArrayList<BillModel> getBills(Kind kind) {
        return new ArrayList<>(bills(kind));
    }

    /** The latest purchase and sales bills together, newest first. */
    public ArrayList<BillModel> getRecentBills(int limit) {
        ArrayList<BillModel> recent = new ArrayList<>(state.purchases);
        recent.addAll(state.sales);
        recent.sort(Comparator.comparing(BillModel::getDate).reversed());
        return new ArrayList<>(recent.subList(0, Math.min(limit, recent.size())));
    }

    /** The total amount of all purchase bills or all sales bills. */
    public double getBillsTotal(Kind kind) {
        return bills(kind).stream().mapToDouble(BillModel::getTotal).sum();
    }

    /** Records a purchase (adds its quantity to stock) or a sale (removes it from stock). */
    public BillModel recordBill(
            Kind kind, String billNo, int productId, int quantity, double unitPrice,
            String party, String panNo, String hsCode) {
        ProductModel product = requireProduct(productId, "Select an existing product.");
        BillModel bill = new BillModel(kind, billNo, productId, product.getModelNo(),
                product.getName(), quantity, unitPrice, party, panNo, hsCode, LocalDateTime.now());
        if (findBill(kind, bill.getBillNo()).isPresent()) {
            throw new IllegalArgumentException("A " + kind.getLabel().toLowerCase()
                    + " with Bill No " + bill.getBillNo() + " already exists.");
        }
        if (kind == Kind.SALE && product.getStock() < quantity) {
            throw new IllegalArgumentException(
                    "Not enough stock (available: " + product.getStock() + ").");
        }
        adjustStock(product, bill.getStockChange());
        bills(kind).add(bill);
        save();
        return bill;
    }

    /** Deletes a bill and reverses its effect on stock. */
    public boolean deleteBill(Kind kind, String billNo) {
        BillModel bill = findBill(kind, billNo).orElse(null);
        if (bill == null) {
            return false;
        }
        ProductModel product = requireProduct(bill.getProductId(), "The "
                + (kind == Kind.PURCHASE ? "purchased" : "sold") + " product no longer exists.");
        if (kind == Kind.PURCHASE && product.getStock() < bill.getQuantity()) {
            throw new IllegalArgumentException(
                    "This stock has already been sold, so the purchase cannot be deleted.");
        }
        adjustStock(product, -bill.getStockChange());
        bills(kind).remove(bill);
        save();
        return true;
    }

    public ArrayList<BillModel> searchBills(Kind kind, String query) {
        String text = normalise(query);
        return filter(bills(kind), bill -> contains(text, bill.getBillNo(),
                bill.getProductName(), bill.getModelNo(), bill.getParty(),
                bill.getPanNo(), bill.getHsCode()));
    }

    // ----- Helpers -----

    private static ProductModel createProduct(int id, ProductInput input, int stock) {
        return new ProductModel(id, input.modelNo, input.name, input.brand,
                input.mrp, input.costPrice, stock, input.reorderThreshold);
    }

    private State createInitialState() {
        State initial = new State();
        initial.brands.add(new BrandModel(initial.nextBrandId++, "Sample"));
        addSeedProduct(initial, "PRD-001", "Product 1", 10.99, 8.00, 3);
        addSeedProduct(initial, "PRD-002", "Product 2", 19.99, 15.00, 5);
        addSeedProduct(initial, "PRD-003", "Product 3", 5.49, 4.00, 4);
        return initial;
    }

    private static void addSeedProduct(
            State target, String modelNo, String name, double mrp, double cost, int threshold) {
        target.products.add(new ProductModel(
                target.nextProductId++, modelNo, name, "Sample", mrp, cost, 0, threshold));
    }

    /** Keeps the items that match, in their original order (linear scan, O(n)). */
    private static <T> ArrayList<T> filter(Collection<T> items, Predicate<T> test) {
        ArrayList<T> matches = new ArrayList<>();
        for (T item : items) {
            if (test.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }

    private static <T> Optional<T> findFirst(Collection<T> items, Predicate<T> test) {
        return items.stream().filter(test).findFirst();
    }

    private static Comparator<ProductModel> productComparator(String field) {
        switch (field) {
            case "MRP":
                return Comparator.comparingDouble(ProductModel::getMrp);
            case "Stock":
                return Comparator.comparingInt(ProductModel::getStock);
            case "Brand":
                return Comparator.comparing(ProductModel::getBrand, String.CASE_INSENSITIVE_ORDER);
            default:
                return Comparator.comparing(ProductModel::getName, String.CASE_INSENSITIVE_ORDER);
        }
    }

    private static boolean hasBrand(ProductModel product, BrandModel brand) {
        return product.getBrand().equalsIgnoreCase(brand.getName());
    }

    private static String normalise(String query) {
        return Validation.trimOrEmpty(query).toLowerCase();
    }

    /** True if any of the values contains the (already lower-cased) text. */
    private static boolean contains(String text, String... values) {
        for (String value : values) {
            if (value.toLowerCase().contains(text)) {
                return true;
            }
        }
        return false;
    }

    private ProductModel requireProduct(int id, String message) {
        return getProduct(id).orElseThrow(() -> new IllegalArgumentException(message));
    }

    private void ensureUniqueModelNo(String modelNo, int excludedId) {
        String value = Validation.requireText(modelNo, "Model No");
        if (state.products.stream().anyMatch(product -> product.getId() != excludedId
                && product.getModelNo().equalsIgnoreCase(value))) {
            throw new IllegalArgumentException("Model No already exists.");
        }
    }

    private void ensureUniqueBrandName(String name, int excludedId) {
        String value = Validation.requireText(name, "Brand name");
        if (state.brands.stream().anyMatch(brand -> brand.getId() != excludedId
                && brand.getName().equalsIgnoreCase(value))) {
            throw new IllegalArgumentException("Brand already exists.");
        }
    }

    private void ensureBrandExists(String brand) {
        String name = Validation.requireText(brand, "Brand");
        if (state.brands.stream().noneMatch(item -> item.getName().equalsIgnoreCase(name))) {
            throw new IllegalArgumentException("Create the brand before assigning it to a product.");
        }
    }

    private boolean isProductReferenced(int id) {
        return state.purchases.stream().anyMatch(bill -> bill.getProductId() == id)
                || state.sales.stream().anyMatch(bill -> bill.getProductId() == id);
    }

    private ArrayList<BillModel> bills(Kind kind) {
        return kind == Kind.PURCHASE ? state.purchases : state.sales;
    }

    /** Bill numbers are compared ignoring case and surrounding spaces. */
    private Optional<BillModel> findBill(Kind kind, String billNo) {
        String key = Validation.trimOrEmpty(billNo);
        return findFirst(bills(kind), bill -> bill.getBillNo().equalsIgnoreCase(key));
    }

    private void adjustStock(ProductModel product, int change) {
        replaceProduct(product.withStock(product.getStock() + change));
    }

    private void replaceProduct(ProductModel replacement) {
        state.products.replaceAll(product ->
                product.getId() == replacement.getId() ? replacement : product);
    }

    private void save() {
        productSearch = null;
        storage.save(state);
    }

    /** Everything in the data file. Renaming this class or its fields would break saved data. */
    private static final class State implements Serializable {
        private static final long serialVersionUID = 2L;

        private final ArrayList<ProductModel> products = new ArrayList<>();
        private final List<BrandModel> brands = new ArrayList<>();
        private final ArrayList<BillModel> purchases = new ArrayList<>();
        private final ArrayList<BillModel> sales = new ArrayList<>();
        private int nextProductId = 1;
        private int nextBrandId = 1;
    }
}
