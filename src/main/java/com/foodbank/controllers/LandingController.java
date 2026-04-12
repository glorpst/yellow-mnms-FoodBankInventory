package com.foodbank.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.ObservableList;
import com.foodbank.SessionManager;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.FoodItem;


public class LandingController {
	@FXML private Label userNameLabel;
	@FXML private TextField itemNameField;
	@FXML private ComboBox<String> categoryComboBox;
	@FXML private TextField quantityField;
	@FXML private DatePicker expirationDatePicker;



	@FXML
	public void initialize() {
		categoryComboBox.getItems().addAll(
				"Canned Goods",
				"Produce",
				"Dairy",
				"Grains",
				"Hygiene"
		);
		itemNameField.setOnAction(null);
		quantityField.setOnAction(null);
	}

	public void setUserName(String name) {
		SessionManager.getInstance().setCurrentUserName(name);
		userNameLabel.setText(name);
	}
	// matches the "On Action" value in Scene Builder
	@FXML
	private void handleAddItem() {
		if (itemNameField == null || quantityField == null) return;
		String itemName = itemNameField.getText().trim();
		String category = categoryComboBox.getValue();
		String quantityText = quantityField.getText().trim();
		String expirationDate = expirationDatePicker.getValue() != null
				? expirationDatePicker.getValue().toString()
				: "";

		int quantity;
		try {
			quantity = Integer.parseInt(quantityText);
		} catch (NumberFormatException e) {
			System.out.println("Quantity must be a number.");
			return;
		}

		FoodItem item = new FoodItem(itemName, category, quantity, expirationDate);
		DatabaseHandler.insertFoodItem(item);
		SessionManager.getInstance().addItem(item);
		System.out.println("Item added: " + itemName);

		// Clear fields after successful add
		itemNameField.clear();
		categoryComboBox.setValue(null);
		quantityField.clear();
		expirationDatePicker.setValue(null);
	}
	@FXML
	private void handleViewDonated() {
		try {
			FXMLLoader loader = new FXMLLoader(
					getClass().getResource("/com/foodbank/views/ItemsDonated.fxml"));
			Parent root = loader.load();

			ItemsDonatedController controller = loader.getController();
			controller.setUserName(SessionManager.getInstance().getCurrentUserName());

			Stage stage = (Stage) itemNameField.getScene().getWindow();
			double width = stage.getWidth();
			double height = stage.getHeight();
			stage.setScene(new Scene(root));
			stage.setWidth(width);
			stage.setHeight(height);
			stage.show();

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
	}

	@FXML
	private void handleSignOut(){
		try {
			FXMLLoader loader = new FXMLLoader(
					getClass().getResource("/com/foodbank/views/SignInScreen.fxml"));
			Parent root = loader.load();

			SignInController controller = loader.getController();
			controller.setUserName(SessionManager.getInstance().getCurrentUserName());

			Stage stage = (Stage) itemNameField.getScene().getWindow();
			double width = stage.getWidth();
			double height = stage.getHeight();
			stage.setScene(new Scene(root));
			stage.setWidth(width);
			stage.setHeight(height);
			stage.show();

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
