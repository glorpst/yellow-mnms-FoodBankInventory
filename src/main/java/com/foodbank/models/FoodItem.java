package com.foodbank.models;

public class FoodItem {
    private int id;
    private String itemName;
    private String category;
    private int quantity;
    private String expirationDate;
    private int calories;
    private int proteinG;
    private int carbsG;
    private int fatG;

    public FoodItem(String itemName, String category, int quantity, String expirationDate) {
        this(0, itemName, category, quantity, expirationDate);
    }

    public FoodItem(int id, String itemName, String category, int quantity, String expirationDate) {
        this.id = id;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getProteinG() {
        return proteinG;
    }

    public void setProteinG(int proteinG) {
        this.proteinG = proteinG;
    }

    public int getCarbsG() {
        return carbsG;
    }

    public void setCarbsG(int carbsG) {
        this.carbsG = carbsG;
    }

    public int getFatG() {
        return fatG;
    }

    public void setFatG(int fatG) {
        this.fatG = fatG;
    }
}
