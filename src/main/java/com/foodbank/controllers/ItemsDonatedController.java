package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.FoodItem;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ItemsDonatedController extends AbstractPageController {
    @FXML
    private TableView<FoodItem> donatedTable;

    @FXML
    private TableColumn<FoodItem, String> itemNameColumn;

    @FXML
    private TableColumn<FoodItem, String> categoryColumn;

    @FXML
    private TableColumn<FoodItem, Integer> quantityColumn;

    @FXML
    private TableColumn<FoodItem, String> expirationDateColumn;

    @FXML
    private Label itemCountLabel;

    @FXML
    private Label wasteRiskLabel;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label categorySummaryLabel;

    @FXML
    private TextField searchField;

    private FilteredList<FoodItem> filteredItems;

    @FXML
    public void initialize() {
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        expirationDateColumn.setCellValueFactory(cellData -> {
            FoodItem item = cellData.getValue();
            String expirationDate = item.getExpirationDate() == null ? "" : item.getExpirationDate();
            String badge = buildExpirationBadge(expirationDate);
            return new SimpleStringProperty(expirationDate + badge);
        });

        donatedTable.setPlaceholder(new Label("No donated items in this session yet."));
        donatedTable.setRowFactory(table -> new TableRow<>() {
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
        donatedTable.getSortOrder().add(expirationDateColumn);
        updateSessionDisplay();
    }

    @Override
    public void refreshView() {
        filteredItems = new FilteredList<>(FXCollections.observableArrayList(sessionManager.getSessionItems()), item -> true);
        SortedList<FoodItem> sortedItems = new SortedList<>(filteredItems);
        sortedItems.comparatorProperty().bind(donatedTable.comparatorProperty());
        donatedTable.setItems(sortedItems);
        if (searchField.getText() != null && !searchField.getText().isBlank()) {
            filteredItems.setPredicate(item -> matchesFilter(item, searchField.getText()));
        }
        itemCountLabel.setText(donatedTable.getItems().size() + " items");
        wasteRiskLabel.setText("Waste Risk: " + DatabaseHandler.getWasteRiskCount());
        categorySummaryLabel.setText(buildCategorySummary());
        donatedTable.sort();
    }

    @Override
    public void updateSessionDisplay() {
        updateSessionLabel(userNameLabel);
    }

    @FXML
    private void handleGoBack() {
        navigate(donatedTable, "/com/foodbank/views/Landing.fxml");
    }

    @FXML
    private void handleViewLunchMenu() {
        navigate(donatedTable, "/com/foodbank/views/LunchMenu.fxml");
    }

    @FXML
    private void handleViewDashboard() {
        navigate(donatedTable, "/com/foodbank/views/AdminDashboard.fxml");
    }

    @FXML
    private void handleViewRecipients() {
        navigate(donatedTable, "/com/foodbank/views/Recipients.fxml");
    }

    @FXML
    private void handleSignOut() {
        signOut(donatedTable);
    }

    private boolean matchesFilter(FoodItem item, String filterText) {
        if (filterText == null || filterText.isBlank()) {
            return true;
        }
        String query = filterText.toLowerCase();
        return item.getItemName().toLowerCase().contains(query)
                || item.getCategory().toLowerCase().contains(query);
    }

    protected String buildCategorySummary() {
        return super.buildCategorySummary();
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

    private String buildNutritionDetails(FoodItem item) {
        return "Calories: " + item.getCalories()
                + "\nProtein: " + item.getProteinG() + "g"
                + "\nCarbs: " + item.getCarbsG() + "g"
                + "\nFat: " + item.getFatG() + "g";
    }

    private long daysUntilExpiry(String expirationDate) {
        if (expirationDate == null || expirationDate.isBlank()) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expirationDate));
    }
}
