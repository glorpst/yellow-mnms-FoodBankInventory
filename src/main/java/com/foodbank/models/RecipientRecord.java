package com.foodbank.models;

public class RecipientRecord {
    private int id;
    private String recipientName;
    private String date;
    private String itemName;
    private String category;
    private int quantity;

    public RecipientRecord(String recipientName, String date, String itemName, String category, int quantity) {
        this(0, recipientName, date, itemName, category, quantity);
    }

    public RecipientRecord(int id, String recipientName, String date, String itemName, String category, int quantity) {
        this.id = id;
        this.recipientName = recipientName;
        this.date = date;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getDate() {
        return date;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }
}
