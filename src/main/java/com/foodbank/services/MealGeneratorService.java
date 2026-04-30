package com.foodbank.services;

import com.foodbank.models.CategoryCatalog;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Meal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MealGeneratorService {
    private static final int DEFAULT_CAPACITY = 50;

    public List<Meal> generateMeals(List<Ingredient> ingredients) {
        List<Ingredient> proteins = sorted(ingredients.stream()
                .filter(ingredient -> CategoryCatalog.isMainCategory(ingredient.getCategory()))
                .toList());
        List<Ingredient> sides = sorted(ingredients.stream()
                .filter(ingredient -> CategoryCatalog.isSideCategory(ingredient.getCategory()))
                .toList());
        List<Ingredient> fruits = sorted(ingredients.stream()
                .filter(ingredient -> CategoryCatalog.isFruitCategory(ingredient.getCategory()))
                .toList());
        List<Ingredient> drinks = sorted(ingredients.stream()
                .filter(ingredient -> CategoryCatalog.isDrinkCategory(ingredient.getCategory()))
                .toList());

        int mealCount = Math.min(Math.min(proteins.size(), fruits.size()), Math.min(sides.size(), drinks.size()));
        if (mealCount == 0) {
            return List.of();
        }

        List<Meal> meals = new ArrayList<>();
        for (int index = 0; index < mealCount; index++) {
            meals.add(new Meal(
                    "AI Generated Name",
                    "AI Generated Description",
                    proteins.get(index),
                    sides.get(index),
                    fruits.get(index),
                    drinks.get(index),
                    DEFAULT_CAPACITY
            ));
        }
        return meals;
    }

    private List<Ingredient> sorted(List<Ingredient> ingredients) {
        return ingredients.stream()
                .filter(ingredient -> ingredient.getQuantityAvailable() > 0)
                .sorted(Comparator.comparing(Ingredient::getName))
                .toList();
    }
}
