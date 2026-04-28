package com.foodbank.models;

public class Ingredient {
    private final int id;
    private final String name;
    private final String category;
    private final int quantityAvailable;

    public Ingredient(int id, String name, String category, int quantityAvailable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantityAvailable = quantityAvailable;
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

    public int getQuantityAvailable() {
        return quantityAvailable;
    }
}
