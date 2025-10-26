package mealplanner;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * User interface layer for Meal Planner application
 */
public class MealPlannerApp {
    private final Scanner scanner;
    private final MealService mealService;
    private final FileService fileService;

    public MealPlannerApp(MealService mealService, FileService fileService) {
        this.scanner = new Scanner(System.in);
        this.mealService = mealService;
        this.fileService = fileService;
    }

    /**
     * Main application loop
     */
    public void run() throws SQLException {
        while (true) {
            System.out.println("What would you like to do (add, show, plan, list plan, save, exit)?");
            System.out.print("> ");
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "add":
                    addMeal();
                    break;
                case "show":
                    showMeals();
                    break;
                case "plan":
                    plan();
                    break;
                case "list plan":
                    listPlan();
                    break;
                case "save":
                    save();
                    break;
                case "exit":
                    System.out.println("Bye!");
                    return;
            }
        }
    }

    /**
     * Handles adding a new meal
     */
    private void addMeal() {
        try {
            Category category = getValidCategory();
            String name = getValidText("Input the meal's name:");
            String ingredientsInput = getValidText("Input the ingredients:");

            List<String> ingredients = mealService.parseIngredients(ingredientsInput);
            mealService.addMeal(category, name, ingredients);

            System.out.println("The meal has been added!");
        } catch (SQLException e) {
            System.err.println("Error adding meal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a meal plan for the week
     */
    private void plan() {
        try {
            for (DayOfWeek day : DayOfWeek.values()) {
                System.out.println(day.getDisplayName());

                for (Category category : Category.values()) {
                    // Получаем список meals для категории
                    List<Meal> categoryMeals =
                            mealService.getMealsByCategory(category.getDisplayName());

                    // Проверяем, есть ли meals в категории
                    if (categoryMeals.isEmpty()) {
                        System.out.println("No meals found for " +
                                category.getDisplayName());
                        continue;
                    }

                    // Сортируем по имени в алфавитном порядке
                    categoryMeals.sort(Comparator.comparing(Meal::getName));

                    // Выводим список
                    for (Meal meal : categoryMeals) {
                        System.out.println(meal.getName());
                    }

                    // Запрашиваем выбор с валидацией
                    Meal mealToAdd = getValidMealChoice(category, day,
                            categoryMeals);

                    mealService.addMealToPlanner(mealToAdd, day, category);
                }
                System.out.printf("Yeah! We planned the meals for %s.\n", day.getDisplayName());
            }
            listPlan();
        } catch (SQLException e) {
            System.err.println("Error creating meal plan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Запрашивает у пользователя выбор meal из списка с валидацией
     */
    private Meal getValidMealChoice(Category category, DayOfWeek
            day, List<Meal> availableMeals) {
        System.out.printf("Choose the %s for %s from the list above:\n",
                category.getDisplayName(), day.getDisplayName());

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            // Проверяем, есть ли введенное имя в списке
            for (Meal meal : availableMeals) {
                if (meal.getName().equalsIgnoreCase(input)) {
                    return meal;
                }
            }

            // Если не найдено
            System.out.println("This meal doesn’t exist. Choose a meal from the list above.");
        }
    }


    /**
     * Lists the current meal plan
     */
    private void listPlan() {
        try {
            for (DayOfWeek day : DayOfWeek.values()) {
                System.out.println(day.getDisplayName());

                for (Category category : Category.values()) {
                    Meal meal = mealService.getPlannedMealByCategoryAndDay(category, day);
                    if (meal != null) {
                        System.out.println(category.getDisplayName() + ": " + meal.getName());
                    }
                }
                System.out.println(); // Пустая строка между днями
            }
        } catch (SQLException e) {
            System.err.println("Error listing plan: " + e.getMessage());
        }
    }

    /**
     * Displays meals from selected category
     */
    private void showMeals() {
        System.out.println("Which category do you want to print (breakfast, lunch, dinner)?");
        System.out.print("> ");
        String category = scanner.nextLine().trim().toLowerCase();

        // Validate category
        if (!mealService.isValidCategory(category)) {
            System.out.println("Wrong meal category! Choose from: breakfast, lunch, dinner.");
            showMeals();
        }

        // Get meals for this category
        List<Meal> categoryMeals = mealService.getMealsByCategory(category);

        // Check if category has any meals
        if (categoryMeals.isEmpty()) {
            System.out.println("No meals found.");
            return;
        }

        // Print category and meals
        System.out.println("Category: " + category);
        for (Meal meal : categoryMeals) {
            System.out.println("\nName: " + meal.getName());
            System.out.println("Ingredients:");
            for (String ingredient : meal.getIngredients()) {
                System.out.println(ingredient);
            }
        }
    }

    /**
     * Saves ingredients to file
     */
    public void save() {
        if (isWeekPalnned() == false) {
            System.out.println("Unable to save. Plan your meals first.");
            return;
        }
        System.out.println("Input a filename:");
        System.out.print("> ");
        String filename = scanner.nextLine().trim();

        List<String> ingredientsList = new ArrayList<>();
        try {
            for (DayOfWeek dayofWeek : DayOfWeek.values()) {
                for (Category category : Category.values()) {
                    Meal meal = mealService.getPlannedMealByCategoryAndDay(category, dayofWeek);
                    mealService.getIngredientsList(meal.getMealId());
                    ingredientsList.addAll(mealService.getIngredientsList(meal.getMealId()));
                }
            }
            Map<String, Long> ingredientsMap = ingredientsList.stream()
                    .collect(Collectors.groupingBy(
                            ingredient -> ingredient,
                            Collectors.counting()
                    ));

            fileService.exportIngredientsToFile(filename, ingredientsMap);
            System.out.println("Saved!");
        } catch (SQLException e) {
            System.err.println("Error saving meal plan: " + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Prompts for valid category
     */
    private Category getValidCategory() {
        while (true) {
            System.out.println("Which meal do you want to add (breakfast, lunch, dinner)?");
            System.out.print("> ");
            String category = scanner.nextLine().trim().toLowerCase();

            if (mealService.isValidCategory(category)) {
                return Category.fromString(category);
            } else {
                System.out.println("Wrong meal category! Choose from: breakfast, lunch, dinner.");
            }
        }
    }

    /**
     * Prompts for valid text input (letters only)
     */
    private String getValidText(String prompt) {
        while (true) {
            System.out.println(prompt);
            System.out.print("> ");
            String text = scanner.nextLine().trim();

            if (mealService.isValidFormat(text)) {
                return text;
            } else {
                System.out.println("Wrong format. Use letters only!");
            }
        }
    }

    public Boolean isWeekPalnned() {
        try {
            for (DayOfWeek day : DayOfWeek.values()) {
                for (Category category : Category.values()) {
                    Meal meal = mealService.getPlannedMealByCategoryAndDay(category, day);
                    if (meal == null) {
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listing plan: " + e.getMessage());
        }
        return  true;
    }
}