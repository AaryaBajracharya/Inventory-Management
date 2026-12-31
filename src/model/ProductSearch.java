package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Searches products. Amounts and dates are looked up by binary search; text that resembles the
 * Model No, name or brand is found by linear search.
 */
final class ProductSearch {
    private final List<ProductModel> products;
    /** Each product under its MRP and its cost price, in hundredths so that they compare exactly. */
    private final SortedIndex<Long, ProductModel> byAmount = new SortedIndex<>();
    /** Each product under every day it was bought or sold. */
    private final SortedIndex<LocalDate, ProductModel> byDate = new SortedIndex<>();

    ProductSearch(List<ProductModel> products, List<BillModel> bills) {
        this.products = products;
        Map<Integer, ProductModel> byId = new HashMap<>();
        for (ProductModel product : products) {
            byId.put(product.getId(), product);
            byAmount.add(toHundredths(product.getMrp()), product);
            byAmount.add(toHundredths(product.getCostPrice()), product);
        }
        for (BillModel bill : bills) {
            ProductModel product = byId.get(bill.getProductId());
            if (product != null) {
                byDate.add(bill.getDate().toLocalDate(), product);
            }
        }
    }

    /** Exact amount or date matches first, then products whose text resembles the query. */
    ArrayList<ProductModel> search(String query) {
        String text = Validation.trimOrEmpty(query).toLowerCase();
        Set<ProductModel> matches = new LinkedHashSet<>(); // Lists each product only once.
        readAmount(text).ifPresent(amount -> matches.addAll(byAmount.find(amount)));
        readDate(text).ifPresent(date -> matches.addAll(byDate.find(date)));
        matches.addAll(findResembling(text));
        return new ArrayList<>(matches);
    }

    /** Linear search for products containing every typed word, in any order: O(n). */
    private List<ProductModel> findResembling(String text) {
        String[] words = text.split("\\s+");
        List<ProductModel> matches = new ArrayList<>();
        for (ProductModel product : products) {
            String details = (product.getModelNo() + " " + product.getName() + " "
                    + product.getBrand()).toLowerCase();
            if (containsAll(details, words)) {
                matches.add(product);
            }
        }
        return matches;
    }

    private static boolean containsAll(String details, String[] words) {
        for (String word : words) {
            if (!details.contains(word)) {
                return false;
            }
        }
        return true;
    }

    /** Reads an amount such as 1500, 1,500 or 1500.50. */
    private static Optional<Long> readAmount(String text) {
        String number = text.replace(",", "");
        return number.matches("\\d+(\\.\\d{1,2})?")
                ? Optional.of(toHundredths(Double.parseDouble(number))) : Optional.empty();
    }

    /** Reads a date written as yyyy-mm-dd. */
    private static Optional<LocalDate> readDate(String text) {
        try {
            return Optional.of(LocalDate.parse(text));
        } catch (DateTimeParseException exception) {
            return Optional.empty();
        }
    }

    private static long toHundredths(double amount) {
        return Math.round(amount * 100);
    }
}
