package mealplanner;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic layer for meal management
 */
public class MealService {
    private final MealRepository repository;
    private final List<Meal> meals;
    private int nextMealId;

    public MealService(MealRepository repository) throws SQLException {
        this.repository = repository;
        this.meals = new ArrayList<>();
        loadMeals();
    }

    /**
     * Loads all meals from database into memory
     */
    private void loadMeals() throws SQLException {
        meals.addAll(repository.findAll());
        nextMealId = repository.getMaxMealId() + 1;
    }

    /**
     * Adds a new meal
     */
    public void addMeal(Category category, String name, List<String> ingredients) throws SQLException {
        Meal meal = new Meal(nextMealId++, category, name, ingredients);
        repository.save(meal);
        meals.add(meal);
    }

    /**
     * Gets all meals
     */
    public List<Meal> getAllMeals() {
        return new ArrayList<>(meals);
    }

    /**
     * Gets meals by category
     */
    public List<Meal> getMealsByCategory(String category) {
        List<Meal> filteredMeals = new ArrayList<>();
        for (Meal meal : meals) {
            if (meal.getCategory().equals(category)) {
                filteredMeals.add(meal);
            }
        }
        return filteredMeals;
    }

    /**
     * Gets planned meal by category and day
     */
    public Meal getPlannedMealByCategoryAndDay(Category searchCategory, DayOfWeek searchDayOfWeek) throws SQLException {
        return repository.getMealByCategoryAndDay(searchCategory, searchDayOfWeek);
    }

    /**
     * Gets list of ingredients by mealId
     */
    public List<String> getIngredientsList(int mealId) throws SQLException {
        return repository.findIngredientsByMealId(mealId);
    }

    /**
     * Checks if there are any meals
     */
    public boolean hasMeals() {
        return !meals.isEmpty();
    }

    /**
     * Validates category input
     */
    public boolean isValidCategory(String category) {
        return category.equals("breakfast") || category.equals("lunch") || category.equals("dinner");
    }

    /**
     * Validates text format (only letters, spaces, and commas)
     */
    public boolean isValidFormat(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }

        // Check if contains only letters, spaces, and commas
        if (!text.matches("[a-zA-Z, ]+")) {
            return false;
        }

        // Split by comma and check each part is not empty/blank
        String[] parts = text.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty() || !trimmed.matches("[a-zA-Z ]+")) {
                return false;
            }
        }

        return true;
    }

    /**
     * Parses ingredients from comma-separated string
     */
    public List<String> parseIngredients(String ingredientsInput) {
        List<String> ingredientList = new ArrayList<>();
        String[] ingredientsArray = ingredientsInput.split(",");
        for (String ingredient : ingredientsArray) {
            ingredientList.add(ingredient.trim());
        }
        return ingredientList;
    }

    /**
     * Adds meal to planner
     */
    public void addMealToPlanner(Meal meal, DayOfWeek dayOfWeek, Category category) throws SQLException {
        repository.saveMealToPlanner(meal, dayOfWeek, category);
    }
}