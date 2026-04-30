package com.foodbank.models;

public class NutritionProfile {
    private final int calories;
    private final int proteinG;
    private final int carbsG;
    private final int fatG;

    public NutritionProfile(int calories, int proteinG, int carbsG, int fatG) {
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
    }

    public int getCalories() {
        return calories;
    }

    public int getProteinG() {
        return proteinG;
    }

    public int getCarbsG() {
        return carbsG;
    }

    public int getFatG() {
        return fatG;
    }
}
