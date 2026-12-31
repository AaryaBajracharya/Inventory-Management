package model;

import java.util.ArrayList;
import java.util.List;

/** Values kept in order of a key, so that a key can be found by binary search. */
final class SortedIndex<K extends Comparable<? super K>, V> {
    private static final class Entry<K, V> {
        private final K key;
        private final V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final List<Entry<K, V>> entries = new ArrayList<>();
    private boolean sorted = true;

    void add(K key, V value) {
        entries.add(new Entry<>(key, value));
        sorted = false;
    }

    /** Every value with exactly this key: O(log n) to find the first, then one step for each. */
    List<V> find(K key) {
        if (!sorted) {
            entries.sort((a, b) -> a.key.compareTo(b.key));
            sorted = true;
        }
        List<V> matches = new ArrayList<>();
        for (int i = firstIndexOf(key);
                i < entries.size() && entries.get(i).key.compareTo(key) == 0; i++) {
            matches.add(entries.get(i).value);
        }
        return matches;
    }

    /** Binary search for the first entry whose key is not below the given one. */
    private int firstIndexOf(K key) {
        int low = 0;
        int high = entries.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (entries.get(middle).key.compareTo(key) < 0) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }
}
