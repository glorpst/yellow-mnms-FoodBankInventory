package com.foodbank.models;

import java.util.List;
import java.util.Locale;

public final class CategoryCatalog {
    public static final List<String> INVENTORY_CATEGORIES = List.of(
            "Protein",
            "Grain",
            "Vegetable",
            "Fruit",
            "Dairy",
            "Beverage",
            "Prepared Food",
            "Canned Goods"
    );

    private CategoryCatalog() {
    }

    public static boolean isMainCategory(String category) {
        return normalized(category).equals("protein");
    }

    public static boolean isSideCategory(String category) {
        String normalized = normalized(category);
        return normalized.equals("grain")
                || normalized.equals("vegetable")
                || normalized.equals("prepared food")
                || normalized.equals("canned goods");
    }

    public static boolean isFruitCategory(String category) {
        return normalized(category).equals("fruit");
    }

    public static boolean isDrinkCategory(String category) {
        String normalized = normalized(category);
        return normalized.equals("beverage") || normalized.equals("dairy");
    }

    public static String normalized(String category) {
        return category == null ? "" : category.trim().toLowerCase(Locale.ROOT);
    }
}
