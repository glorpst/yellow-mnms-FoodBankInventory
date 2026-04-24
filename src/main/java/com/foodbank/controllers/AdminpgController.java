package com.foodbank.controllers;

import com.foodbank.dao.DatabaseHandler;
import com.foodbank.models.FoodItem;
import com.foodbank.services.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


public class AdminpgController {
	@FXML private Label userNameLabel;
	@FXML private TextField itemNameField;
	@FXML private ComboBox<String> categoryComboBox;
	@FXML private ComboBox<String> deleteInvBox;
	@FXML private ComboBox<String> deleteNeedBox;
	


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
		deleteNeedBox.getItems().addAll(DatabaseHandler.getItemNames("need"));
		deleteInvBox.getItems().addAll(DatabaseHandler.getItemNames("inventory"));

	}

	public void setUserName(String name) {
		SessionManager.getInstance().setCurrentUserName(name);
		userNameLabel.setText(name);
	}

	// matches the "On Action" value in Scene Builder
	@FXML
	private void handleAddItem() {
		if (itemNameField == null || itemNameField.getText().trim().isEmpty()) return;

		String itemName = itemNameField.getText().trim();
		String category = categoryComboBox.getValue();

		FoodItem item = new FoodItem(itemName, category, 1, "1/1/1");
		DatabaseHandler.insertFoodItem(item);
		System.out.println("Item added: " + itemName);

		// Clear fields after successful add
		itemNameField.clear();
		categoryComboBox.setValue(null);
	}

	@FXML
	private void handleViewDonated() {
		try {
			FXMLLoader loader = new FXMLLoader(
					getClass().getResource("/com/foodbank/views/Inventory.fxml"));
			Parent root = loader.load();

			InventoryController controller = loader.getController();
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

	@FXML
	private void handleDeleteNeed(){
		DatabaseHandler.deleteNeedItem(deleteNeedBox.getValue());
		deleteNeedBox.getItems().setAll(DatabaseHandler.getItemNames("need"));

	}

	@FXML
	private void handleDeleteInv(){
		DatabaseHandler.deleteInventoryItem(deleteInvBox.getValue());
		deleteInvBox.getItems().setAll(DatabaseHandler.getItemNames("inventory"));

	}

	@FXML
	private void handleClearInv(){
		DatabaseHandler.clearInventoryTable();
		deleteInvBox.getItems().setAll(DatabaseHandler.getItemNames("inventory"));
	}

	@FXML
	private void handleClearNeed(){
		DatabaseHandler.clearNeedTable();
		deleteNeedBox.getItems().setAll(DatabaseHandler.getItemNames("need"));
	}
}
