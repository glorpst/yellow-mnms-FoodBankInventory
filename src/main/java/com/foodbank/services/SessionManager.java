package com.foodbank.services;

import com.foodbank.models.FoodItem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SessionManager {

    private static SessionManager instance;
    private ObservableList<FoodItem> sessionItems = FXCollections.observableArrayList();
    private String currentUserName = "";

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public ObservableList<FoodItem> getSessionItems() {
        return sessionItems;
    }

    public void addItem(FoodItem item) {
        sessionItems.add(item);
        System.out.println("Session now has: " + sessionItems.size() + " items"); // debug line
    }

    public String getCurrentUserName() {
        return currentUserName;
    }

    public void setCurrentUserName(String name) {
        currentUserName = name;
    }
}
