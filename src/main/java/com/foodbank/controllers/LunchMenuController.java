package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Meal;
import com.foodbank.models.ReservationOutcome;
import com.foodbank.services.MealGeneratorService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class LunchMenuController extends AbstractPageController {
    private final MealGeneratorService mealGeneratorService = new MealGeneratorService();

    @FXML
    private Label userNameLabel;

    @FXML
    private VBox mealsContainer;

    @FXML
    private Label menuStatusLabel;

    @FXML
    public void initialize() {
        updateSessionDisplay();
    }

    @Override
    public void refreshView() {
        if (sessionManager.getLunchMeals().isEmpty()) {
            generateMenu();
        }
        renderMeals();
    }

    @Override
    public void updateSessionDisplay() {
        updateSessionLabel(userNameLabel);
    }

    @FXML
    private void handleRefreshMenu() {
        generateMenu();
        renderMeals();
    }

    @FXML
    private void handleViewDonor() {
        navigate(mealsContainer, "/com/foodbank/views/Landing.fxml");
    }

    @FXML
    private void handleViewItems() {
        navigate(mealsContainer, "/com/foodbank/views/ItemsDonated.fxml");
    }

    @FXML
    private void handleViewDashboard() {
        navigate(mealsContainer, "/com/foodbank/views/AdminDashboard.fxml");
    }

    @FXML
    private void handleViewRecipients() {
        navigate(mealsContainer, "/com/foodbank/views/Recipients.fxml");
    }

    @FXML
    private void handleSignOut() {
        signOut(mealsContainer);
    }

    private void generateMenu() {
        List<Ingredient> ingredients = DatabaseHandler.getAvailableInventoryIngredients();
        if (ingredients.isEmpty()) {
            ingredients = DatabaseHandler.getAllIngredients();
        }
        List<Meal> meals = mealGeneratorService.generateMeals(ingredients);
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

            Label main = new Label("Main: " + meal.getMain().getName());
            Label side = new Label("Side: " + meal.getSide().getName());
            Label fruit = new Label("Fruit: " + meal.getFruit().getName());
            Label drink = new Label("Drink: " + meal.getDrink().getName());
            main.getStyleClass().add("meal-detail");
            side.getStyleClass().add("meal-detail");
            fruit.getStyleClass().add("meal-detail");
            drink.getStyleClass().add("meal-detail");

            Label spotsLabel = new Label("Spots Remaining: " + meal.getWaitlistManager().getSpotsRemaining());
            Label reservationsLabel = new Label("Reservations: " + meal.getWaitlistManager().getReservationCount() + "/" + meal.getWaitlistManager().getCapacity());
            Label waitlistLabel = new Label("Waitlist Size: " + meal.getWaitlistManager().getWaitlistSize());
            spotsLabel.getStyleClass().add("info-badge");
            reservationsLabel.getStyleClass().add("info-badge");
            waitlistLabel.getStyleClass().add("warning-badge");

            HBox statsRow = new HBox(10, spotsLabel, reservationsLabel, waitlistLabel);
            statsRow.setPadding(new Insets(4, 0, 4, 0));

            Button addPersonButton = new Button("Add Person");
            addPersonButton.getStyleClass().add("primary-button");
            addPersonButton.setOnAction(event -> handleAddPerson(meal));

            Label queuePreview = new Label(buildWaitlistPreview(meal));
            queuePreview.getStyleClass().add("muted-label");
            queuePreview.setWrapText(true);

            HBox footer = new HBox();
            HBox.setHgrow(addPersonButton, Priority.NEVER);
            footer.getChildren().add(addPersonButton);

            card.getChildren().addAll(mealName, description, main, side, fruit, drink, statsRow, queuePreview, footer);
            mealsContainer.getChildren().add(card);
        }
    }

    private void handleAddPerson(Meal meal) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Person");
        dialog.setHeaderText("Reserve a meal or join the waitlist");
        dialog.setContentText("Name:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }

        String name = result.get().trim();
        if (name.isBlank()) {
            showError("Lunch menu error", "Please enter a name.");
            return;
        }

        ReservationOutcome outcome = meal.getWaitlistManager().addPerson(name);
        menuStatusLabel.setText(outcome == ReservationOutcome.RESERVED
                ? name + " reserved a lunch spot."
                : name + " was added to the waitlist.");
        renderMeals();
    }

    private String buildWaitlistPreview(Meal meal) {
        if (meal.getWaitlistManager().getWaitlistSize() == 0) {
            return "Waitlist: empty";
        }
        return "Waitlist: " + String.join(", ", meal.getWaitlistManager().getWaitlistNames());
    }
}
