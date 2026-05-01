package com.foodbank.controllers;

import java.util.List;
import java.util.Optional;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Meal;
import com.foodbank.services.SpoonacularService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LunchMenuController extends AbstractPageController {

	private final SpoonacularService recipeService = new SpoonacularService();

	@FXML
	private VBox mealsContainer;

	@FXML
	private Label menuStatusLabel;

	@FXML
	public void initialize() {
	}

	@Override
	public void refreshView() {
		if (sessionManager.getLunchMeals().isEmpty()) {
			generateMenu();
		}
		renderMeals();
	}

	@FXML
	private void handleRefreshMenu() {
		generateMenu();
		renderMeals();
	}

	private void generateMenu() {
		List<Ingredient> available = DatabaseHandler.getAvailableInventoryIngredients();
		final List<Ingredient> finalIngredients = available.isEmpty() ? DatabaseHandler.getAllIngredients() : available;

		List<Meal> meals = recipeService.findRecipeIngredients().stream()
				.map(r -> recipeService.createMealRecipe(r, finalIngredients))
				.collect(java.util.stream.Collectors.toList());

		sessionManager.setLunchMeals(FXCollections.observableArrayList(meals));
		menuStatusLabel.setText(meals.isEmpty()
				? "No complete meals could be generated from the current ingredient inventory."
				: meals.size() + " meals generated for today.");
	}

	private void renderMeals() {
		mealsContainer.getChildren().clear();

		if (sessionManager.getLunchMeals().isEmpty()) {
			Label emptyLabel = new Label("No meals available yet. Use Refresh Menu to generate today's options.");
			emptyLabel.getStyleClass().add("muted-label");
			mealsContainer.getChildren().add(emptyLabel);
			return;
		}

		for (Meal meal : sessionManager.getLunchMeals()) {
			VBox card = new VBox(10);
			card.getStyleClass().add("card");

			Label mealName = new Label(meal.getMealName());
			mealName.getStyleClass().add("card-title");

			Label description = new Label(meal.getMealDescription());
			description.getStyleClass().add("muted-label");
			description.setWrapText(true);

			// 1. Declare the ImageView OUTSIDE the 'if' block so it stays in scope
			ImageView imageView = new ImageView();

			// 2. Try to load the image if a URL exists
			if (meal.getImageUrl() != null && !meal.getImageUrl().isEmpty()) {
				try {
					Image img = new Image(meal.getImageUrl(), 250, 150, true, true);
					imageView.setImage(img);
				} catch (Exception e) {
					System.err.println("Could not load image for: " + meal.getMealName());
				}
			}

			VBox ingredientsBox = new VBox(5);
			// Updated to reflect "Key Ingredient" instead of Entree
			if (meal.getMain() != null)
				ingredientsBox.getChildren().add(new Label("Key Ingredient: " + meal.getMain().getName()));
			if (meal.getFruit() != null)
				ingredientsBox.getChildren().add(new Label("Fruit: " + meal.getFruit().getName()));
			if (meal.getDrink() != null)
				ingredientsBox.getChildren().add(new Label("Drink: " + meal.getDrink().getName()));

			Button acceptButton = new Button("Accept & Cook Recipe");
			acceptButton.getStyleClass().add("primary-button");
			acceptButton.setOnAction(event -> handleAcceptRecipe(meal));

			HBox footer = new HBox();
			HBox.setHgrow(acceptButton, Priority.NEVER);
			footer.getChildren().add(acceptButton);

			// 3. Add the imageView to the card!
			card.getChildren().addAll(mealName, description, imageView, ingredientsBox, footer);
			mealsContainer.getChildren().add(card);
		}
	}

	private void handleAcceptRecipe(Meal meal) {
		// Implementing your bulk creation idea!
		TextInputDialog dialog = new TextInputDialog("50"); // Defaulting to 50 servings
		dialog.setTitle("Process Recipe");
		dialog.setHeaderText("Accepting: " + meal.getMealName());
		dialog.setContentText("How many servings will the kitchen prepare?");

		Optional<String> result = dialog.showAndWait();
		if (result.isEmpty())
			return;

		try {
			int servings = Integer.parseInt(result.get().trim());
			if (servings <= 0)
				throw new NumberFormatException();

			// Deduct the ingredients from the database based on servings
			if (meal.getMain() != null)
				DatabaseHandler.decreaseInventoryQuantity(meal.getMain().getId(), servings);
			// if (meal.getSide() != null)
			// DatabaseHandler.decreaseInventoryQuantity(meal.getSide().getId(), servings);
			if (meal.getFruit() != null)
				DatabaseHandler.decreaseInventoryQuantity(meal.getFruit().getId(), servings);
			if (meal.getDrink() != null)
				DatabaseHandler.decreaseInventoryQuantity(meal.getDrink().getId(), servings);

			menuStatusLabel
					.setText("Success: Deducted ingredients for " + servings + " servings of " + meal.getMealName());

			// Remove from the available generation list
			sessionManager.getLunchMeals().remove(meal);
			renderMeals();

		} catch (NumberFormatException e) {
			menuStatusLabel.setText("Error: Please enter a valid positive number for servings.");
		} catch (RuntimeException e) {
			menuStatusLabel.setText(
					"Inventory Error: Not enough items in stock to fulfill " + result.get().trim() + " servings.");
		}
	}
}
