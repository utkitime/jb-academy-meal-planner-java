package mealplanner;

import java.util.List;

class Meal {
    private int mealId;
    private Category category;
    private String name;
    private List<String> ingredients;

    public Meal(int mealId, Category category, String name, List<String> ingredients) {
        this.mealId = mealId;
        this.category = category;
        this.name = name;
        this.ingredients = ingredients;
    }

    public int getMealId() {
        return mealId;
    }

    public Category getCategoryEnum() {
        return category;
    }

    public String getCategory() {
        return category.getDisplayName();
    }

    public String getName() {
        return name;
    }

    public List<String> getIngredients() {
        return ingredients;
    }
}
