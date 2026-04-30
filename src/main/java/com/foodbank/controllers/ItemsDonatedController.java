package com.foodbank.controllers;

import com.foodbank.models.CategoryCatalog;
import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.DistributionRecord;
import com.foodbank.models.ExpirationStatus;
import com.foodbank.models.FoodItem;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ItemsDonatedController extends AbstractPageController {

    @FXML private Label inventoryCountLabel;
    @FXML private Label inventorySummaryLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TableView<FoodItem> inventoryTable;
    @FXML private TableColumn<FoodItem, String> itemNameColumn;
    @FXML private TableColumn<FoodItem, String> categoryColumn;
    @FXML private TableColumn<FoodItem, Integer> quantityColumn;
    @FXML private TableColumn<FoodItem, String> expirationDateColumn;
    @FXML private TableColumn<FoodItem, String> statusColumn;
    @FXML private TableColumn<FoodItem, FoodItem> actionsColumn;

    private FilteredList<FoodItem> filteredItems;
    private Timeline refreshTimeline;

    @FXML
    public void initialize() {
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        expirationDateColumn.setCellValueFactory(new PropertyValueFactory<>("expirationDate"));
        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(computeStatus(cellData.getValue().getExpirationDate()).name()));
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().removeAll("success-badge", "warning-badge", "danger-badge");
                if (empty || value == null) {
                    setText(null);
                    return;
                }
                switch (value) {
                    case "FRESH" -> { setText("Fresh"); getStyleClass().add("success-badge"); }
                    case "EXPIRING_SOON" -> { setText("Expiring Soon"); getStyleClass().add("warning-badge"); }
                    case "EXPIRED" -> { setText("Expired"); getStyleClass().add("danger-badge"); }
                    default -> setText(value);
                }
            }
        });

        actionsColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        actionsColumn.setCellFactory(col -> new TableCell<FoodItem, FoodItem>() {
            private final Button distributeBtn = new Button("Distribute");
            private final Button decreaseBtn = new Button("Decrease Qty");
            private final Button trashBtn = new Button("Trash Item");
            private final HBox box = new HBox(6, distributeBtn, decreaseBtn, trashBtn);

            {
                distributeBtn.getStyleClass().add("primary-button");
                decreaseBtn.getStyleClass().add("ghost-button");
                trashBtn.getStyleClass().addAll("ghost-button", "danger-button");

                distributeBtn.setOnAction(e -> {
                    FoodItem item = getItem();
                    if (item != null) showDistributeDialogForItem(item);
                });
                decreaseBtn.setOnAction(e -> {
                    FoodItem item = getItem();
                    if (item != null) {
                        DatabaseHandler.decreaseInventoryQuantity(item.getId(), 1);
                        refreshView();
                    }
                });
                trashBtn.setOnAction(e -> {
                    FoodItem item = getItem();
                    if (item != null) {
                        DatabaseHandler.removeInventoryItem(item.getId());
                        refreshView();
                    }
                });
            }

            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                boolean isAdmin = sessionManager.isAdmin();
                decreaseBtn.setDisable(!isAdmin);
                trashBtn.setDisable(!isAdmin);
                setGraphic(box);
            }
        });

        inventoryTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("risk-red-row", "risk-yellow-row");
                setTooltip(null);
                if (!empty && item != null) {
                    setTooltip(new Tooltip(buildNutritionDetails(item)));
                    ExpirationStatus status = computeStatus(item.getExpirationDate());
                    if (status == ExpirationStatus.EXPIRED) getStyleClass().add("risk-red-row");
                    else if (status == ExpirationStatus.EXPIRING_SOON) getStyleClass().add("risk-yellow-row");
                }
            }
        });

        List<String> categories = new ArrayList<>();
        categories.add("All Categories");
        categories.addAll(CategoryCatalog.INVENTORY_CATEGORIES);
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
        categoryComboBox.getSelectionModel().selectFirst();

        statusComboBox.setItems(FXCollections.observableArrayList(
                "All Statuses", "Fresh", "Expiring Soon", "Expired"));
        statusComboBox.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        categoryComboBox.valueProperty().addListener((obs, old, newVal) -> applyFilters());
        statusComboBox.valueProperty().addListener((obs, old, newVal) -> applyFilters());

        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (inventoryTable.getScene() == null) {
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
        ObservableList<FoodItem> all = FXCollections.observableArrayList(DatabaseHandler.getAllInventory());
        filteredItems = new FilteredList<>(all, item -> true);
        SortedList<FoodItem> sorted = new SortedList<>(filteredItems);
        sorted.comparatorProperty().bind(inventoryTable.comparatorProperty());
        inventoryTable.setItems(sorted);
        applyFilters();
        inventorySummaryLabel.setText(buildCategorySummary());
    }

    private void applyFilters() {
        if (filteredItems == null) return;
        String localSearch = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String topSearch = mainLayoutController != null ? mainLayoutController.getTopSearchText().toLowerCase() : "";
        String query = !localSearch.isEmpty() ? localSearch : topSearch;

        String selectedCategory = categoryComboBox.getValue();
        String selectedStatus = statusComboBox.getValue();

        filteredItems.setPredicate(item -> {
            boolean matchesText = query.isEmpty()
                    || item.getItemName().toLowerCase().contains(query)
                    || item.getCategory().toLowerCase().contains(query);

            boolean matchesCategory = selectedCategory == null
                    || selectedCategory.equals("All Categories")
                    || item.getCategory().equalsIgnoreCase(selectedCategory);

            boolean matchesStatus = true;
            if (selectedStatus != null && !selectedStatus.equals("All Statuses")) {
                ExpirationStatus status = computeStatus(item.getExpirationDate());
                matchesStatus = switch (selectedStatus) {
                    case "Fresh" -> status == ExpirationStatus.FRESH;
                    case "Expiring Soon" -> status == ExpirationStatus.EXPIRING_SOON;
                    case "Expired" -> status == ExpirationStatus.EXPIRED;
                    default -> true;
                };
            }
            return matchesText && matchesCategory && matchesStatus;
        });

        int count = inventoryTable.getItems().size();
        if (inventoryCountLabel != null) {
            inventoryCountLabel.setText(count + " item" + (count == 1 ? "" : "s"));
        }
    }

    private void showDistributeDialogForItem(FoodItem selectedItem) {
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
                        showError("Inventory error", "Enter a quantity between 1 and " + selectedItem.getQuantity() + ".");
                        return;
                    }
                    String recipientName = recipientField.getText().trim();
                    if (recipientName.isBlank()) {
                        showError("Inventory error", "Recipient name is required.");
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
                    showError("Inventory error", "Quantity must be a whole number.");
                } catch (Exception e) {
                    showError("Inventory error", e.getMessage());
                }
            }
        });
    }

    private ExpirationStatus computeStatus(String expirationDate) {
        if (expirationDate == null || expirationDate.isBlank()) return ExpirationStatus.FRESH;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expirationDate));
        if (days < 0) return ExpirationStatus.EXPIRED;
        if (days <= 14) return ExpirationStatus.EXPIRING_SOON;
        return ExpirationStatus.FRESH;
    }

    private String buildNutritionDetails(FoodItem item) {
        return "Calories: " + item.getCalories()
                + "\nProtein: " + item.getProteinG() + "g"
                + "\nCarbs: " + item.getCarbsG() + "g"
                + "\nFat: " + item.getFatG() + "g";
    }
}
