package com.foodbank.models;

public class DistributionRecord {
    private int id;
    private int inventoryItemId;
    private String itemName;
    private String category;
    private int quantity;
    private String distributedDate;
    private String recipientName;

    public static DistributionRecord forInventoryItem(int inventoryItemId, String itemName, String category, int quantity, String distributedDate, String recipientName) {
        return new DistributionRecord(0, inventoryItemId, itemName, category, quantity, distributedDate, recipientName);
    }

    public DistributionRecord(int id, String itemName, String category, int quantity, String distributedDate, String recipientName) {
        this(id, 0, itemName, category, quantity, distributedDate, recipientName);
    }

    public DistributionRecord(int id, int inventoryItemId, String itemName, String category, int quantity, String distributedDate, String recipientName) {
        this.id = id;
        this.inventoryItemId = inventoryItemId;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.distributedDate = distributedDate;
        this.recipientName = recipientName;
    }

    public int getId() {
        return id;
    }

    public int getInventoryItemId() {
        return inventoryItemId;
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

    public String getDistributedDate() {
        return distributedDate;
    }

    public String getRecipientName() {
        return recipientName;
    }
}
