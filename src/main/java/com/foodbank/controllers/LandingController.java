package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.FoodItem;
import com.foodbank.models.CategoryCatalog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class LandingController extends AbstractPageController {
    private final ObservableList<String> categories = FXCollections.observableArrayList(CategoryCatalog.INVENTORY_CATEGORIES);

    @FXML
    private Label userNameLabel;

    @FXML
    private TextField itemNameField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField quantityField;

    @FXML
    private DatePicker expirationDatePicker;

    @FXML
    private Label categorySummaryLabel;

    @FXML
    public void initialize() {
        categoryComboBox.setItems(categories);
        updateSessionDisplay();
    }

    @Override
    public void refreshView() {
        categorySummaryLabel.setText(buildCategorySummary());
    }

    @Override
    public void updateSessionDisplay() {
        updateSessionLabel(userNameLabel);
    }

    @FXML
    private void handleAddItem() {
        String itemName = safeTrim(itemNameField.getText());
        String category = categoryComboBox.getValue();
        String quantityText = safeTrim(quantityField.getText());
        LocalDate expirationDate = expirationDatePicker.getValue();

        if (itemName.isEmpty() || category == null || quantityText.isEmpty() || expirationDate == null) {
            showError("Donor form error", "Please complete all donation fields before adding an item.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException exception) {
            showError("Donor form error", "Quantity must be a whole number.");
            return;
        }

        if (quantity <= 0) {
            showError("Donor form error", "Quantity must be greater than zero.");
            return;
        }

        FoodItem item = new FoodItem(itemName, category, quantity, expirationDate.toString());
        DatabaseHandler.insertFoodItem(item);
        sessionManager.addItem(item);

        itemNameField.clear();
        categoryComboBox.getSelectionModel().clearSelection();
        quantityField.clear();
        expirationDatePicker.setValue(null);
        categorySummaryLabel.setText(buildCategorySummary());
    }

    @FXML
    private void handleViewDonated() {
        navigate(userNameLabel, "/com/foodbank/views/ItemsDonated.fxml");
    }

    @FXML
    private void handleViewLunchMenu() {
        navigate(userNameLabel, "/com/foodbank/views/LunchMenu.fxml");
    }

    @FXML
    private void handleViewDashboard() {
        navigate(userNameLabel, "/com/foodbank/views/AdminDashboard.fxml");
    }

    @FXML
    private void handleViewRecipients() {
        navigate(userNameLabel, "/com/foodbank/views/Recipients.fxml");
    }

    @FXML
    private void handleSignOut() {
        signOut(userNameLabel);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
