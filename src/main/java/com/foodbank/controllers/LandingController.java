package com.foodbank.controllers;

import com.foodbank.models.CategoryCatalog;
import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.FoodItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class LandingController extends AbstractPageController {
    private final ObservableList<String> categories =
            FXCollections.observableArrayList(CategoryCatalog.INVENTORY_CATEGORIES);

    @FXML private TextField itemNameField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField quantityField;
    @FXML private DatePicker expirationDatePicker;
    @FXML private Label previewNameLabel;
    @FXML private Label previewCategoryLabel;
    @FXML private Label previewQuantityLabel;
    @FXML private Label previewExpirationLabel;

    @FXML
    public void initialize() {
        categoryComboBox.setItems(categories);
        itemNameField.textProperty().addListener((obs, old, newVal) -> updatePreview());
        categoryComboBox.valueProperty().addListener((obs, old, newVal) -> updatePreview());
        quantityField.textProperty().addListener((obs, old, newVal) -> updatePreview());
        expirationDatePicker.valueProperty().addListener((obs, old, newVal) -> updatePreview());
        updatePreview();
    }

    @Override
    public void refreshView() {
        updatePreview();
    }

    private void updatePreview() {
        String name = itemNameField.getText() == null ? "" : itemNameField.getText().trim();
        String category = categoryComboBox.getValue();
        String qty = quantityField.getText() == null ? "" : quantityField.getText().trim();
        LocalDate expDate = expirationDatePicker.getValue();

        previewNameLabel.setText(name.isEmpty() ? "Item Name" : name);
        previewCategoryLabel.setText("Category: " + (category == null ? "—" : category));
        previewQuantityLabel.setText("Quantity: " + (qty.isEmpty() ? "—" : qty));
        previewExpirationLabel.setText("Expires: " + (expDate == null ? "—" : expDate.toString()));
    }

    @FXML
    private void handleAddItem() {
        String itemName = safeTrim(itemNameField.getText());
        String category = categoryComboBox.getValue();
        String quantityText = safeTrim(quantityField.getText());
        LocalDate expirationDate = expirationDatePicker.getValue();

        if (itemName.isEmpty() || category == null || quantityText.isEmpty() || expirationDate == null) {
            showError("Add Item error", "Please complete all fields before saving.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            showError("Add Item error", "Quantity must be a whole number.");
            return;
        }

        if (quantity <= 0) {
            showError("Add Item error", "Quantity must be greater than zero.");
            return;
        }

        FoodItem item = new FoodItem(itemName, category, quantity, expirationDate.toString());
        DatabaseHandler.insertFoodItem(item);
        sessionManager.addItem(item);

        itemNameField.clear();
        categoryComboBox.getSelectionModel().clearSelection();
        quantityField.clear();
        expirationDatePicker.setValue(null);
        updatePreview();
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
