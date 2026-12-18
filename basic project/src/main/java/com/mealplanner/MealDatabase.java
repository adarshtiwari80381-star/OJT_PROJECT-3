package com.mealplanner;

import java.util.ArrayList;

/**
 * Provides the catalog of predefined meal recipes across Breakfast, Lunch, Dinner, and Snacks.
 */
public class MealDatabase {

    public static ArrayList<Recipe> loadMeals() {

        ArrayList<Recipe> meals = new ArrayList<>();

        addMeal(meals, 101, "Poha", "Breakfast", "Poha, Onion, Peanuts", 15);
        addMeal(meals, 102, "Upma", "Breakfast", "Semolina, Vegetables", 20);
        addMeal(meals, 103, "Idli", "Breakfast", "Rice, Urad Dal", 20);
        addMeal(meals, 104, "Masala Dosa", "Breakfast", "Rice, Potato, Spices", 25);
        addMeal(meals, 105, "Aloo Paratha", "Breakfast", "Wheat, Potato", 25);
        addMeal(meals, 106, "Besan Chilla", "Breakfast", "Besan, Onion, Tomato", 15);
        addMeal(meals, 107, "Oats", "Breakfast", "Oats, Milk, Fruits", 10);
        addMeal(meals, 108, "Vegetable Sandwich", "Breakfast", "Bread, Vegetables", 15);
        addMeal(meals, 109, "Dhokla", "Breakfast", "Besan, Curd", 20);
        addMeal(meals, 110, "Paneer Bhurji", "Breakfast", "Paneer, Onion, Tomato", 20);

        addMeal(meals, 201, "Paneer Butter Masala", "Lunch", "Paneer, Tomato, Cream", 30);
        addMeal(meals, 202, "Dal Rice", "Lunch", "Dal, Rice, Spices", 25);
        addMeal(meals, 203, "Rajma Chawal", "Lunch", "Rajma, Rice", 35);
        addMeal(meals, 204, "Chole Bhature", "Lunch", "Chickpeas, Flour", 40);
        addMeal(meals, 205, "Veg Pulao", "Lunch", "Rice, Vegetables", 25);
        addMeal(meals, 206, "Palak Paneer", "Lunch", "Spinach, Paneer", 30);
        addMeal(meals, 207, "Aloo Gobi", "Lunch", "Potato, Cauliflower", 25);
        addMeal(meals, 208, "Veg Biryani", "Lunch", "Rice, Vegetables, Spices", 40);
        addMeal(meals, 209, "Kadhi Rice", "Lunch", "Curd, Besan, Rice", 30);
        addMeal(meals, 210, "Mix Veg Roti", "Lunch", "Vegetables, Wheat", 30);

        addMeal(meals, 301, "Paneer Tikka", "Dinner", "Paneer, Spices", 25);
        addMeal(meals, 302, "Veg Fried Rice", "Dinner", "Rice, Vegetables", 20);
        addMeal(meals, 303, "Pasta", "Dinner", "Pasta, Tomato Sauce", 25);
        addMeal(meals, 304, "Veg Manchurian", "Dinner", "Vegetables, Flour", 30);
        addMeal(meals, 305, "Roti Sabzi", "Dinner", "Wheat, Vegetables", 25);
        addMeal(meals, 306, "Matar Paneer", "Dinner", "Paneer, Peas", 30);
        addMeal(meals, 307, "Dal Khichdi", "Dinner", "Rice, Dal", 20);
        addMeal(meals, 308, "Stuffed Paratha", "Dinner", "Wheat, Potato", 25);
        addMeal(meals, 309, "Veg Soup", "Dinner", "Mixed Vegetables", 15);
        addMeal(meals, 310, "Paneer Pulao", "Dinner", "Paneer, Rice", 25);

        addMeal(meals, 401, "Fruit Salad", "Snacks", "Apple, Banana, Grapes", 10);
        addMeal(meals, 402, "Roasted Peanuts", "Snacks", "Peanuts, Salt", 5);
        addMeal(meals, 403, "Sprouts Chaat", "Snacks", "Sprouts, Onion, Tomato", 10);
        addMeal(meals, 404, "Vegetable Sandwich", "Snacks", "Bread, Vegetables", 10);
        addMeal(meals, 405, "Corn Chaat", "Snacks", "Corn, Lemon, Spices", 10);
        addMeal(meals, 406, "Masala Makhana", "Snacks", "Makhana, Spices", 10);
        addMeal(meals, 407, "Peanut Chikki", "Snacks", "Peanuts, Jaggery", 10);
        addMeal(meals, 408, "Banana Shake", "Snacks", "Banana, Milk", 5);
        addMeal(meals, 409, "Dahi Chaat", "Snacks", "Curd, Chutney", 10);
        addMeal(meals, 410, "Boiled Corn", "Snacks", "Corn, Salt", 10);

        return meals;
    }

    private static void addMeal(ArrayList<Recipe> meals,
                                int id,
                                String name,
                                String category,
                                String ingredients,
                                int time) {

        Recipe recipe = new Recipe(id, name, category, ingredients, time);

        meals.add(recipe);
    }
}
