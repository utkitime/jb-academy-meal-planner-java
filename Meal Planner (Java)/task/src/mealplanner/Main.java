package mealplanner;

import java.io.File;
import java.sql.SQLException;

/**
 * Entry point for Meal Planner application
 */
public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = null;

        try {
            // Initialize database connection
            dbManager = new DatabaseManager();

            // Create repository and service layers
            MealRepository repository = new MealRepository(dbManager.getConnection());
            MealService mealService = new MealService(repository);
            FileService fileService = new FileService();

            // Create and run application
            MealPlannerApp app = new MealPlannerApp(mealService,  fileService);
            app.run();

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close database connection
            if (dbManager != null) {
                dbManager.close();
            }
        }
    }
}