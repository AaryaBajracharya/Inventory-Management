package model;

import java.util.*;

/**
 * The sub-panels open over the current page, kept as a stack (LIFO): opening one pushes
 * it on top, and going back pops it to uncover the one below.
 */
public final class NavigationStack<T> {
    private final Deque<T> open = new ArrayDeque<>();

    /** Opens a panel on top of the others: amortised O(1). */
    public void push(T panel) { open.push(panel); }

    /** Closes the top panel: O(1). Does nothing if none is open. */
    public void pop() { open.poll(); }

    /** The panel on top, or empty if none is open: O(1). */
    public Optional<T> peek() { return Optional.ofNullable(open.peek()); }

    /** The panel that pop would uncover, or empty if there is none: O(1). */
    public Optional<T> peekBelow() { return open.stream().skip(1).findFirst(); }
}
