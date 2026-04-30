package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.RecipientRecord;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class RecipientsController extends AbstractPageController {

    @FXML private TextField recipientSearchField;
    @FXML private DatePicker searchDatePicker;
    @FXML private TableView<RecipientRecord> recipientsTable;
    @FXML private TableColumn<RecipientRecord, String> recipientNameColumn;
    @FXML private TableColumn<RecipientRecord, String> recipientDateColumn;
    @FXML private TableColumn<RecipientRecord, String> recipientItemColumn;
    @FXML private TableColumn<RecipientRecord, Integer> recipientQuantityColumn;
    @FXML private TableColumn<RecipientRecord, String> recipientCategoryColumn;
    @FXML private Label recipientResultsLabel;

    @FXML
    public void initialize() {
        recipientNameColumn.setCellValueFactory(new PropertyValueFactory<>("recipientName"));
        recipientDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        recipientItemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        recipientQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        recipientCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        recipientSearchField.textProperty().addListener((obs, old, newVal) -> runSearch());
        searchDatePicker.valueProperty().addListener((obs, old, newVal) -> runSearch());
    }

    @Override
    public void refreshView() {
        runSearch();
    }

    @FXML
    private void handleSearch() {
        runSearch();
    }

    private void runSearch() {
        String localQuery = recipientSearchField.getText() == null ? "" : recipientSearchField.getText().trim();
        String topQuery = mainLayoutController != null ? mainLayoutController.getTopSearchText() : "";
        String nameQuery = !localQuery.isEmpty() ? localQuery : topQuery;
        LocalDate selectedDate = searchDatePicker.getValue();

        var results = FXCollections.observableArrayList(
                DatabaseHandler.searchRecipients(nameQuery, selectedDate));
        recipientsTable.setItems(results);
        recipientResultsLabel.setText(results.size() + " recipient record" + (results.size() == 1 ? "" : "s"));
    }
}
