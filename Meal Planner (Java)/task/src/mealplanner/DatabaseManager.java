package mealplanner;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connection and initialization
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:postgresql:meals_db";
    private static final String USER = "postgres";
    private static final String PASS = "1111";

    private Connection connection;

    public DatabaseManager() throws SQLException {
        connect();
        initializeSchema();
    }

    public void connect() {
        try {
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            if (connection != null) {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
            // Don't continue if connection failed
            return;
        }
    }

    private void initializeSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Create meals table
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS meals (" +
                    "category VARCHAR(1024) NOT NULL, " +
                    "meal VARCHAR(1024) NOT NULL, " +
                    "meal_id INTEGER PRIMARY KEY" +
                    ")");

            // Create ingredients table
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS ingredients (" +
                    "ingredient VARCHAR(1024) NOT NULL, " +
                    "ingredient_id INTEGER, " +
                    "meal_id INTEGER" +
                    ")");

            // Create plan table
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS plan (" +
                    "meal_option VARCHAR(1024) NOT NULL, " +
                    "meal_category VARCHAR(1024) NOT NULL, " +
                    "meal_id INTEGER" +
                    ")");
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}