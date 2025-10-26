package mealplanner;

public enum Category {
    BREAKFAST ("breakfast"),
    LUNCH ("lunch"),
    DINNER ("dinner");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parse category from string input (case-insensitive)
     */
    public static Category fromString(String category) {
        if (category == null) {
            return null;
        }

        for (Category c : Category.values()) {
            if (c.displayName.equalsIgnoreCase(category)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Check if string is a valid category
     */
    public static boolean isValid(String category) {
        return fromString(category) != null;
    }

    /**
     * Get all categories as comma-separated string
     */
    public static String getAllCategoriesString() {
        return "breakfast, lunch, dinner";
    }

    @Override
    public String toString() {
        return displayName;
    }
}
