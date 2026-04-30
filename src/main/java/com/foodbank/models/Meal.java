package com.foodbank.models;

public class Meal {
    private final String mealName;
    private final String mealDescription;
    private final Ingredient main;
    private final Ingredient side;
    private final Ingredient fruit;
    private final Ingredient drink;
    private final WaitlistManager waitlistManager;

    public Meal(String mealName,
                String mealDescription,
                Ingredient main,
                Ingredient side,
                Ingredient fruit,
                Ingredient drink,
                int capacity) {
        this.mealName = mealName;
        this.mealDescription = mealDescription;
        this.main = main;
        this.side = side;
        this.fruit = fruit;
        this.drink = drink;
        this.waitlistManager = new WaitlistManager(capacity);
    }

    public String getMealName() {
        return mealName;
    }

    public String getMealDescription() {
        return mealDescription;
    }

    public Ingredient getMain() {
        return main;
    }

    public Ingredient getSide() {
        return side;
    }

    public Ingredient getFruit() {
        return fruit;
    }

    public Ingredient getDrink() {
        return drink;
    }

    public WaitlistManager getWaitlistManager() {
        return waitlistManager;
    }
}
