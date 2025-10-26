package mealplanner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Meal entities
 * Handles all database operations
 */
public class MealRepository {
    private final Connection connection;

    public MealRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Loads all meals from database
     */
    public List<Meal> findAll() throws SQLException {
        List<Meal> meals = new ArrayList<>();

        try (Statement statement = connection.createStatement();
             ResultSet mealsRs = statement.executeQuery("SELECT * FROM meals ORDER BY meal_id")) {

            while (mealsRs.next()) {
                int mealId = mealsRs.getInt("meal_id");
                String categoryStr = mealsRs.getString("category");
                Category category = Category.fromString(categoryStr);
                String mealName = mealsRs.getString("meal");

                List<String> ingredients = findIngredientsByMealId(mealId);
                meals.add(new Meal(mealId, category, mealName, ingredients));
            }
        }

        return meals;
    }

    /**
     * Finds ingredients for a specific meal
     */
    public List<String> findIngredientsByMealId(int mealId) throws SQLException {
        List<String> ingredients = new ArrayList<>();

        try (Statement statement = connection.createStatement();
             ResultSet ingredientsRs = statement.executeQuery(
                     "SELECT ingredient FROM ingredients WHERE meal_id = " + mealId +
                             " ORDER BY ingredient_id")) {

            while (ingredientsRs.next()) {
                ingredients.add(ingredientsRs.getString("ingredient"));
            }
        }

        return ingredients;
    }

    /**
     * Saves a new meal to database
     */
    public void save(Meal meal) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Insert meal
            statement.executeUpdate("INSERT INTO meals (category, meal, meal_id) VALUES (" +
                    "'" + meal.getCategory() + "', '" + meal.getName() + "', " + meal.getMealId() + ")");

            // Insert ingredients
            int ingredientId = 1;
            for (String ingredient : meal.getIngredients()) {
                statement.executeUpdate("INSERT INTO ingredients (ingredient, ingredient_id, meal_id) VALUES (" +
                        "'" + ingredient + "', " + ingredientId + ", " + meal.getMealId() + ")");
                ingredientId++;
            }
        }
    }

    /**
     * Gets the maximum meal ID from database
     */
    public int getMaxMealId() throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT MAX(meal_id) as max_id FROM meals")) {

            if (rs.next()) {
                return rs.getInt("max_id");
            }
        }
        return 0;
    }

    /**
     * Save meal to planned meals for a week
     */
    public void saveMealToPlanner(Meal meal, DayOfWeek dayOfWeek, Category category) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO plan (meal_option, meal_category, meal_id) VALUES (" +
                    "'" + dayOfWeek.getDisplayName() + "', '" + category.getDisplayName() + "', " + meal.getMealId() + ")");
        }
    }

    /**
     * Get meal from planner by category and day
     */
    public Meal getMealByCategoryAndDay(Category searchCategory, DayOfWeek searchDayOfWeek) throws SQLException {
        String query = "SELECT m.meal_id, m.category, m.meal " +
                       "FROM plan p " +
                       "JOIN meals m ON p.meal_id = m.meal_id " +
                       "WHERE p.meal_category = '" + searchCategory.getDisplayName() + "' " +
                       "AND p.meal_option = '" + searchDayOfWeek.getDisplayName() + "'";

        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(query)) {

            if (rs.next()) {
                int mealId = rs.getInt("meal_id");
                String categoryStr = rs.getString("category");
                Category category = Category.fromString(categoryStr);
                String mealName = rs.getString("meal");

                List<String> ingredients = findIngredientsByMealId(mealId);
                return new Meal(mealId, category, mealName, ingredients);
            }

            return null; // Если план не найден
        }
    }
}