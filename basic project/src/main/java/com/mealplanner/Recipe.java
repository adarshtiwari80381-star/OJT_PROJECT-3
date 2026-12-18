package com.mealplanner;

/**
 * Represents a meal recipe entry stored in {@link MealDatabase}.
 */
public class Recipe {
    private final int id;
    private final String name;
    private final String category;
    private final String ingredients;
    private final int time;

    /**
     * Creates a new Recipe instance.
     *
     * @param id          unique numeric meal identifier
     * @param name        display name of the meal
     * @param category    meal category (Breakfast, Lunch, Dinner, Snacks)
     * @param ingredients comma-separated list of key ingredients
     * @param time        preparation time in minutes
     */
    public Recipe(int id, String name, String category, String ingredients, int time) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.ingredients = ingredients;
        this.time = time;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getIngredients() {
        return ingredients;
    }

    public int getTime() {
        return time;
    }

    @Override
    public String toString() {
        return "Recipe{id=" + id + ", name='" + name + "', category='" + category + "', time=" + time + " min}";
    }
}
