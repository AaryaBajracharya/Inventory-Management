package model;

/** Shared input checks used by the models and the repository. */
public final class Validation {
    private Validation() {
    }

    /** Returns the trimmed value, or throws if it is null or blank. */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    /** Returns the trimmed value, or "" for null. */
    public static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /** Returns the number, or throws if it is NaN, infinite or negative. */
    public static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException(fieldName + " must be a non-negative number.");
        }
        return value;
    }
}
