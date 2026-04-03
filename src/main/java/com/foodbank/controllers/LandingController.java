package com.foodbank.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.FoodItem;

public class LandingController {
	@FXML
	private Button testButton;

	// matches the "On Action" value in Scene Builder
	@FXML
	private void handleTestClick(ActionEvent event) {
		System.out.println("Button clicked, telling database to save an item...");
		FoodItem mockItem = new FoodItem("Tomato Soup", "Canned Goods", 50, "2026-01-01");
		DatabaseHandler.insertFoodItem(mockItem);
		DatabaseHandler.getAllInventory();
		testButton.setText("Item Saved!");
	}
}
