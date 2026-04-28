package com.foodbank;

import com.foodbank.models.FoodItem;
import com.foodbank.models.Meal;
import com.foodbank.models.UserRole;
import com.foodbank.models.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SessionManager {
    private static SessionManager instance;
    private final ObservableList<FoodItem> sessionItems;
    private final ObservableList<Meal> lunchMeals;
    private UserSession currentSession;

    private SessionManager() {
        this.sessionItems = FXCollections.observableArrayList();
        this.lunchMeals = FXCollections.observableArrayList();
        this.currentSession = UserSession.signedOut();
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public ObservableList<FoodItem> getSessionItems() {
        return sessionItems;
    }

    public ObservableList<Meal> getLunchMeals() {
        return lunchMeals;
    }

    public void addItem(FoodItem item) {
        sessionItems.add(item);
    }

    public void setLunchMeals(ObservableList<Meal> meals) {
        lunchMeals.setAll(meals);
    }

    public String getCurrentUserName() {
        return currentSession.isSignedIn() ? currentSession.getUserName() : null;
    }

    public void setCurrentUserName(String currentUserName) {
        if (currentSession.isSignedIn()) {
            currentSession = new UserSession(currentUserName, currentSession.getRole());
        }
    }

    public boolean isAdmin() {
        return currentSession.isSignedIn() && currentSession.getRole() == UserRole.ADMIN;
    }

    public void setAdmin(boolean admin) {
        if (currentSession.isSignedIn()) {
            currentSession = new UserSession(currentSession.getUserName(), admin ? UserRole.ADMIN : UserRole.STAFF);
        }
    }

    public void signIn(String userName, UserRole role) {
        this.currentSession = new UserSession(userName, role);
    }

    public void signOut() {
        this.currentSession = UserSession.signedOut();
        this.sessionItems.clear();
        this.lunchMeals.clear();
    }

    public UserSession getCurrentSession() {
        return currentSession;
    }

    public boolean isSignedIn() {
        return currentSession.isSignedIn();
    }

    public String getSessionDisplayText() {
        return currentSession.getDisplayText();
    }
}
