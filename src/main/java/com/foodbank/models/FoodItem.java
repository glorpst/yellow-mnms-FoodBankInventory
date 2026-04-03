package com.foodbank.models;

public class FoodItem {

	// these variables must match the columns we decide to use in the SQLite db exactly
    private int id;
    private String itemName;
    private String category;
    private int quantity;
    private String expirationDate;

	// reads from the database
    public FoodItem(int id, String itemName, String category, int quantity, String expirationDate) {
        this.id = id;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

	// writes to the database
    public FoodItem(String itemName, String category, int quantity, String expirationDate) {
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }


	// getters and setters for database entry
    public int getId() {
        return id;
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
        if (quantity >= 0) {
            this.quantity = quantity;
        } else {
            System.out.println("Error: Cannot set a negative inventory quantity.");
        }
    }

    public String getExpirationDate() {
        return expirationDate;
    }
    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }
}
