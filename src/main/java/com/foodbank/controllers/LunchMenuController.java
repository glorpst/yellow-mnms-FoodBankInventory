package com.foodbank.controllers;

import java.util.List;
import java.util.Optional;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Meal;
import com.foodbank.models.ReservationOutcome;
import com.foodbank.services.MealGeneratorService;
import com.foodbank.services.SpoonacularService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LunchMenuController extends AbstractPageController {
	// private final MealGeneratorService mealGeneratorService = new
	// MealGeneratorService();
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

	// private void generateMenu() {
	// List<Ingredient> ingredients =
	// DatabaseHandler.getAvailableInventoryIngredients();
	// if (ingredients.isEmpty()) {
	// ingredients = DatabaseHandler.getAllIngredients();
	// }
	// List<Meal> meals = mealGeneratorService.generateMeals(ingredients);
	// sessionManager.setLunchMeals(FXCollections.observableArrayList(meals));
	// menuStatusLabel.setText(meals.isEmpty()
	// ? "No complete meals could be generated from the current ingredient
	// inventory."
	// : meals.size() + " meals generated for today.");
	// }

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

			// Label main = new Label("Main: " + meal.getMain().getName());
			// Label side = new Label("Side: " + meal.getSide().getName());
			// Label fruit = new Label("Fruit: " + meal.getFruit().getName());
			// Label drink = new Label("Drink: " + meal.getDrink().getName());
			// main.getStyleClass().add("meal-detail");
			// side.getStyleClass().add("meal-detail");
			// fruit.getStyleClass().add("meal-detail");
			// drink.getStyleClass().add("meal-detail");

			Label spotsLabel = new Label("Spots: " + meal.getWaitlistManager().getSpotsRemaining());
			Label reservationsLabel = new Label("Reserved: " + meal.getWaitlistManager().getReservationCount()
					+ "/" + meal.getWaitlistManager().getCapacity());
			Label waitlistLabel = new Label("Waitlist: " + meal.getWaitlistManager().getWaitlistSize());
			spotsLabel.getStyleClass().add("info-badge");
			reservationsLabel.getStyleClass().add("success-badge");
			waitlistLabel.getStyleClass().add("warning-badge");

			HBox statsRow = new HBox(10, spotsLabel, reservationsLabel, waitlistLabel);
			statsRow.setPadding(new Insets(4, 0, 4, 0));

			Label queuePreview = new Label(buildWaitlistPreview(meal));
			queuePreview.getStyleClass().add("muted-label");
			queuePreview.setWrapText(true);

			Button addPersonButton = new Button("Add Person");
			addPersonButton.getStyleClass().add("primary-button");
			addPersonButton.setOnAction(event -> handleAddPerson(meal));

			HBox footer = new HBox();
			HBox.setHgrow(addPersonButton, Priority.NEVER);
			footer.getChildren().add(addPersonButton);

			// card.getChildren().addAll(mealName, description, main, side, fruit, drink,
			// statsRow, queuePreview, footer);
			card.getChildren().addAll(mealName, description, statsRow, queuePreview, footer);
			mealsContainer.getChildren().add(card);
		}
	}

	// TODO this is not named properly because I have edited functionality but retained the method names
	private void handleAddPerson(Meal meal) {
		menuStatusLabel.setText("Success: " + meal.getMealName() + " has been processed.");
        sessionManager.getLunchMeals().remove(meal);
        renderMeals();
		// TextInputDialog dialog = new TextInputDialog();
		// dialog.setTitle("Add Person");
		// dialog.setHeaderText("Reserve a meal or join the waitlist");
		// dialog.setContentText("Name:");
		//
		// Optional<String> result = dialog.showAndWait();
		// if (result.isEmpty())
		// return;
		//
		// String name = result.get().trim();
		// if (name.isBlank()) {
		// showError("Lunch menu error", "Please enter a name.");
		// return;
		// }
		//
		// ReservationOutcome outcome = meal.getWaitlistManager().addPerson(name);
		// menuStatusLabel.setText(outcome == ReservationOutcome.RESERVED
		// ? name + " reserved a lunch spot."
		// : name + " was added to the waitlist.");
		// renderMeals();
	}

	private String buildWaitlistPreview(Meal meal) {
		if (meal.getWaitlistManager().getWaitlistSize() == 0)
			return "Waitlist: empty";
		return "Waitlist: " + String.join(", ", meal.getWaitlistManager().getWaitlistNames());
	}
}
