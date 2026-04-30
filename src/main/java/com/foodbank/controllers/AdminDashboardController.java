package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.DistributionRecord;
import com.foodbank.models.FoodItem;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class AdminDashboardController extends AbstractPageController {
    @FXML
    private Label userNameLabel;

    @FXML
    private Label totalInventoryLabel;

    @FXML
    private Label totalDonatedLabel;

    @FXML
    private Label itemsExpiringSoonLabel;

    @FXML
    private Label totalDistributionsLabel;

    @FXML
    private Label wasteRiskLabel;

    @FXML
    private Label categorySummaryLabel;

    @FXML
    private BarChart<String, Number> categoryChart;

    @FXML
    private TableView<FoodItem> inventoryTable;

    @FXML
    private TableColumn<FoodItem, String> itemNameColumn;

    @FXML
    private TableColumn<FoodItem, String> categoryColumn;

    @FXML
    private TableColumn<FoodItem, Integer> quantityColumn;

    @FXML
    private TableColumn<FoodItem, String> expirationDateColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Label expiringSoonLabel;

    @FXML
    private Button decreaseQuantityButton;

    @FXML
    private Button removeItemButton;

    private FilteredList<FoodItem> filteredItems;

    @FXML
    public void initialize() {
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        expirationDateColumn.setCellValueFactory(cellData -> {
            FoodItem item = cellData.getValue();
            String expirationDate = item.getExpirationDate() == null ? "" : item.getExpirationDate();
            return new SimpleStringProperty(expirationDate + buildExpirationBadge(expirationDate));
        });

        inventoryTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("risk-red-row", "risk-yellow-row");
                if (empty || item == null) {
                    setTooltip(null);
                    return;
                }
                setTooltip(new Tooltip(buildNutritionDetails(item)));
                long daysUntilExpiry = daysUntilExpiry(item.getExpirationDate());
                if (daysUntilExpiry >= 0 && daysUntilExpiry <= 7) {
                    getStyleClass().add("risk-red-row");
                } else if (daysUntilExpiry >= 0 && daysUntilExpiry <= 14) {
                    getStyleClass().add("risk-yellow-row");
                }
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (filteredItems != null) {
                filteredItems.setPredicate(item -> matchesFilter(item, newValue));
            }
        });
        inventoryTable.getSortOrder().add(expirationDateColumn);
        updateSessionDisplay();
    }

    @Override
    public void refreshView() {
        ObservableList<FoodItem> inventoryItems = FXCollections.observableArrayList(DatabaseHandler.getAllInventory());
        filteredItems = new FilteredList<>(inventoryItems, item -> true);
        SortedList<FoodItem> sortedItems = new SortedList<>(filteredItems);
        sortedItems.comparatorProperty().bind(inventoryTable.comparatorProperty());
        inventoryTable.setItems(sortedItems);
        if (searchField.getText() != null && !searchField.getText().isBlank()) {
            filteredItems.setPredicate(item -> matchesFilter(item, searchField.getText()));
        }

        totalInventoryLabel.setText(String.valueOf(DatabaseHandler.getTotalInventoryQuantity()));
        totalDonatedLabel.setText(String.valueOf(DatabaseHandler.getTotalDonatedQuantity()));
        itemsExpiringSoonLabel.setText(String.valueOf(DatabaseHandler.getExpiringWithinDaysCount(14)));
        totalDistributionsLabel.setText(String.valueOf(DatabaseHandler.getTotalDistributedQuantity()));
        wasteRiskLabel.setText("Waste Risk: " + DatabaseHandler.getWasteRiskCount());
        categorySummaryLabel.setText(buildSummary(DatabaseHandler.getInventoryTotalsByCategory()));
        expiringSoonLabel.setText(buildExpiringSoonSummary());
        refreshChart();
        updateActionState();
        inventoryTable.sort();
    }

    @Override
    public void updateSessionDisplay() {
        updateSessionLabel(userNameLabel);
    }

    @FXML
    private void handleDistributeItem() {
        FoodItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an inventory item to distribute.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Distribute Item");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField quantityField = new TextField();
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

        quantityField.setText("1");

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    int quantity = Integer.parseInt(quantityField.getText().trim());
                    if (quantity <= 0 || quantity > selectedItem.getQuantity()) {
                        showError("Dashboard error", "Enter a quantity between 1 and the available amount.");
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
                } catch (NumberFormatException exception) {
                    showError("Dashboard error", "Quantity must be a whole number.");
                }
            }
        });
    }

    @FXML
    private void handleDecreaseQuantity() {
        if (!sessionManager.isAdmin()) {
            return;
        }
        FoodItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an inventory item to decrease.");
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
                        showError("Dashboard error", "Enter a quantity between 1 and the available amount.");
                        return;
                    }
                    DatabaseHandler.decreaseInventoryQuantity(selectedItem.getId(), amount);
                    refreshView();
                } catch (NumberFormatException exception) {
                    showError("Dashboard error", "Quantity must be a whole number.");
                }
            }
        });
    }

    @FXML
    private void handleRemoveItem() {
        if (!sessionManager.isAdmin()) {
            return;
        }
        FoodItem selectedItem = inventoryTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Dashboard error", "Please select an inventory item to remove.");
            return;
        }
        DatabaseHandler.removeInventoryItem(selectedItem.getId());
        refreshView();
    }

    @FXML
    private void handleViewDonor() {
        navigate(inventoryTable, "/com/foodbank/views/Landing.fxml");
    }

    @FXML
    private void handleViewItems() {
        navigate(inventoryTable, "/com/foodbank/views/ItemsDonated.fxml");
    }

    @FXML
    private void handleViewLunchMenu() {
        navigate(inventoryTable, "/com/foodbank/views/LunchMenu.fxml");
    }

    @FXML
    private void handleViewRecipients() {
        navigate(inventoryTable, "/com/foodbank/views/Recipients.fxml");
    }

    @FXML
    private void handleSignOut() {
        signOut(inventoryTable);
    }

    private void refreshChart() {
        categoryChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : DatabaseHandler.getInventoryTotalsByCategory().entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        categoryChart.getData().add(series);
    }

    private String buildCategorySummary(Map<String, Integer> totals) {
        return buildSummary(totals);
    }

    private String buildExpiringSoonSummary() {
        return DatabaseHandler.getExpiringSoonItems(14).stream()
                .limit(5)
                .map(item -> item.getItemName() + " (" + item.getExpirationDate() + ")")
                .reduce((first, second) -> first + " | " + second)
                .orElse("No at-risk inventory right now.");
    }

    private String buildExpirationBadge(String expirationDate) {
        long days = daysUntilExpiry(expirationDate);
        if (days < 0) {
            return "  EXPIRED";
        }
        if (days <= 14) {
            return "  " + days + "d left";
        }
        return "";
    }

    private long daysUntilExpiry(String expirationDate) {
        if (expirationDate == null || expirationDate.isBlank()) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expirationDate));
    }

    private boolean matchesFilter(FoodItem item, String filterText) {
        if (filterText == null || filterText.isBlank()) {
            return true;
        }
        String query = filterText.toLowerCase();
        return item.getItemName().toLowerCase().contains(query)
                || item.getCategory().toLowerCase().contains(query);
    }

    private String buildNutritionDetails(FoodItem item) {
        return "Calories: " + item.getCalories()
                + "\nProtein: " + item.getProteinG() + "g"
                + "\nCarbs: " + item.getCarbsG() + "g"
                + "\nFat: " + item.getFatG() + "g";
    }

    private void updateActionState() {
        boolean isAdmin = sessionManager.isAdmin();
        decreaseQuantityButton.setDisable(!isAdmin);
        removeItemButton.setDisable(!isAdmin);
    }

    private String buildSummary(Map<String, Integer> totals) {
        StringBuilder summary = new StringBuilder();
        for (String category : com.foodbank.models.CategoryCatalog.INVENTORY_CATEGORIES) {
            if (!summary.isEmpty()) {
                summary.append(" | ");
            }
            summary.append(category).append(": ").append(totals.getOrDefault(category, 0));
        }
        return summary.toString();
    }
}
