package com.foodbank.controllers;

public enum AppPage {
    DASHBOARD("/com/foodbank/views/DashboardPage.fxml", "Dashboard"),
    INVENTORY("/com/foodbank/views/InventoryPage.fxml", "Inventory"),
    ADD_ITEM("/com/foodbank/views/AddItemPage.fxml", "Add Item"),
    ANALYTICS("/com/foodbank/views/AnalyticsPage.fxml", "Analytics"),
    LUNCH_MENU("/com/foodbank/views/LunchMenuPage.fxml", "Lunch Menu"),
    RECIPIENTS("/com/foodbank/views/RecipientsPage.fxml", "Recipients");

    private final String fxmlPath;
    private final String title;

    AppPage(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title = title;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public String getTitle() {
        return title;
    }
}
