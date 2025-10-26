package mealplanner;

/**
 * Enum representing days of the week for meal planning
 */
public enum DayOfWeek {
    MONDAY("Monday"),
    TUESDAY("Tuesday"),
    WEDNESDAY("Wednesday"),
    THURSDAY("Thursday"),
    FRIDAY("Friday"),
    SATURDAY("Saturday"),
    SUNDAY("Sunday");

    private final String displayName;

    DayOfWeek(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parse day from string input (case-insensitive)
     */
    public static DayOfWeek fromString(String day) {
        if (day == null) {
            return null;
        }

        for (DayOfWeek dow : DayOfWeek.values()) {
            if (dow.displayName.equalsIgnoreCase(day)) {
                return dow;
            }
        }
        return null;
    }

    /**
     * Check if string is a valid day
     */
    public static boolean isValidDay(String day) {
        return fromString(day) != null;
    }

    /**
     * Get all days as comma-separated string for error messages
     */
    public static String getAllDaysString() {
        StringBuilder sb = new StringBuilder();
        DayOfWeek[] days = values();
        for (int i = 0; i < days.length; i++) {
            sb.append(days[i].getDisplayName());
            if (i < days.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return displayName;
    }
}