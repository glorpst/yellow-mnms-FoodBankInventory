package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.DistributionRecord;
import com.foodbank.models.FoodItem;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AdminDashboardController extends AbstractPageController {

    @FXML private Label totalItemsLabel;
    @FXML private Label expiringSoonLabel;
    @FXML private Label recentlyAddedLabel;
    @FXML private Label totalDistributionsLabel;
    @FXML private Label prioritySummaryLabel;
    @FXML private ListView<String> priorityItemsList;
    @FXML private Button distributeItemButton;
    @FXML private Button decreaseQuantityButton;
    @FXML private Button removeItemButton;
    @FXML private BarChart<String, Number> categoryChart;
    @FXML private ProgressIndicator loadingIndicator;

    private List<FoodItem> priorityFoodItems = new ArrayList<>();
    private Timeline refreshTimeline;

    @FXML
    public void initialize() {
        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (priorityItemsList.getScene() == null) {
                refreshTimeline.stop();
                return;
            }
            refreshView();
        }));
        refreshTimeline.setCycleCount(Animation.INDEFINITE);
        refreshTimeline.play();
    }

    @Override
    public void refreshView() {
        if (loadingIndicator != null) loadingIndicator.setVisible(true);

        totalItemsLabel.setText(String.valueOf(DatabaseHandler.getTotalInventoryQuantity()));
        expiringSoonLabel.setText(String.valueOf(DatabaseHandler.getExpiringWithinDaysCount(14)));
        recentlyAddedLabel.setText(String.valueOf(sessionManager.getSessionItems().size()));
        totalDistributionsLabel.setText(String.valueOf(DatabaseHandler.getTotalDistributedQuantity()));

        buildPriorityItems();
        refreshChart();
        updateActionState();

        if (loadingIndicator != null) loadingIndicator.setVisible(false);
    }

    private void buildPriorityItems() {
        priorityFoodItems = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();

        List<FoodItem> expiring = DatabaseHandler.getExpiringSoonItems(14);
        expiring.stream().limit(5).forEach(item -> {
            priorityFoodItems.add(item);
            addedIds.add(item.getId());
        });

        for (FoodItem sessionItem : sessionManager.getSessionItems()) {
            if (!addedIds.contains(sessionItem.getId()) && priorityFoodItems.size() < 10) {
                priorityFoodItems.add(sessionItem);
                addedIds.add(sessionItem.getId());
            }
        }

        ObservableList<String> displayItems = FXCollections.observableArrayList(
                priorityFoodItems.stream()
                        .map(item -> {
                            String expDate = item.getExpirationDate();
                            String status;
                            String datePart;
                            if (expDate != null && !expDate.isBlank()) {
                                long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expDate));
                                if (days < 0) {
                                    status = "Expired";
                                } else if (days <= 14) {
                                    status = "Expiring Soon";
                                } else {
                                    status = "Fresh";
                                }
                                datePart = " | exp: " + expDate;
                            } else {
                                status = "Fresh";
                                datePart = "";
                            }
                            return status + " | " + item.getItemName()
                                    + " | Qty: " + item.getQuantity()
                                    + datePart;
                        })
                        .toList()
        );
        priorityItemsList.setItems(displayItems);

        String summary = expiring.isEmpty()
                ? "No items expiring within 14 days."
                : expiring.size() + " item(s) expiring within 14 days — action recommended.";
        prioritySummaryLabel.setText(summary);
    }

    private void refreshChart() {
        categoryChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : DatabaseHandler.getInventoryTotalsByCategory().entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        categoryChart.getData().add(series);
    }

    private void updateActionState() {
        boolean isAdmin = sessionManager.isAdmin();
        if (decreaseQuantityButton != null) decreaseQuantityButton.setDisable(!isAdmin);
        if (removeItemButton != null) removeItemButton.setDisable(!isAdmin);
    }

    private FoodItem resolveSelectedItem() {
        int index = priorityItemsList.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= priorityFoodItems.size()) return null;
        return priorityFoodItems.get(index);
    }

    @FXML
    private void handleDistributeItem() {
        FoodItem selectedItem = resolveSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an item from the Priority Items list.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Distribute Item");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField quantityField = new TextField("1");
        TextField recipientField = new TextField();
        DatePicker datePicker = new DatePicker(LocalDate.now());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("Item"), 0, 0);
        grid.add(new Label(selectedItem.getItemName() + " (" + selectedItem.getCategory() + ")"), 1, 0);
        grid.add(new Label("Quantity"), 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(new Label("Recipient"), 0, 2);
        grid.add(recipientField, 1, 2);
        grid.add(new Label("Date"), 0, 3);
        grid.add(datePicker, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    if (quantity <= 0 || quantity > selectedItem.getQuantity()) {
                        showError("Dashboard error", "Enter a quantity between 1 and " + selectedItem.getQuantity() + ".");
                        return;
                    }
                    String recipientName = recipientField.getText().trim();
                    if (recipientName.isBlank()) {
                        showError("Dashboard error", "Recipient name is required.");
                        return;
                    }
                    DistributionRecord record = DistributionRecord.forInventoryItem(
                            selectedItem.getId(),
                            selectedItem.getItemName(),
                            selectedItem.getCategory(),
                            quantity,
                            datePicker.getValue().toString(),
                            recipientName
                    );
                    DatabaseHandler.insertDistribution(record);
                    refreshView();
                } catch (NumberFormatException e) {
                    showError("Dashboard error", "Quantity must be a whole number.");
                } catch (Exception e) {
                    showError("Dashboard error", e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleDecreaseQuantity() {
        if (!ensureAdminAccess()) return;
        FoodItem selectedItem = resolveSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an item from the Priority Items list.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Decrease Quantity");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField quantityField = new TextField("1");
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("Item"), 0, 0);
        grid.add(new Label(selectedItem.getItemName()), 1, 0);
        grid.add(new Label("Decrease By"), 0, 1);
        grid.add(quantityField, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    int amount = Integer.parseInt(quantityField.getText().trim());
                    if (amount <= 0 || amount > selectedItem.getQuantity()) {
                        showError("Dashboard error", "Enter a value between 1 and " + selectedItem.getQuantity() + ".");
                        return;
                    }
                    DatabaseHandler.decreaseInventoryQuantity(selectedItem.getId(), amount);
                    refreshView();
                } catch (NumberFormatException e) {
                    showError("Dashboard error", "Quantity must be a whole number.");
                }
            }
        });
    }

    @FXML
    private void handleRemoveItem() {
        if (!ensureAdminAccess()) return;
        FoodItem selectedItem = resolveSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an item from the Priority Items list.");
            return;
        }
        DatabaseHandler.removeInventoryItem(selectedItem.getId());
        refreshView();
    }
}
