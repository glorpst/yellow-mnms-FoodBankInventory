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
    @FXML
    private Label userNameLabel;

    @FXML
    private TextField recipientSearchField;

    @FXML
    private DatePicker searchDatePicker;

    @FXML
    private TableView<RecipientRecord> recipientsTable;

    @FXML
    private TableColumn<RecipientRecord, String> recipientNameColumn;

    @FXML
    private TableColumn<RecipientRecord, String> recipientDateColumn;

    @FXML
    private TableColumn<RecipientRecord, String> recipientItemColumn;

    @FXML
    private TableColumn<RecipientRecord, Integer> recipientQuantityColumn;

    @FXML
    private TableColumn<RecipientRecord, String> recipientCategoryColumn;

    @FXML
    private Label recipientResultsLabel;

    @FXML
    public void initialize() {
        recipientNameColumn.setCellValueFactory(new PropertyValueFactory<>("recipientName"));
        recipientDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        recipientItemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        recipientQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        recipientCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        updateSessionDisplay();
    }

    @Override
    public void refreshView() {
        runSearch();
    }

    @Override
    public void updateSessionDisplay() {
        updateSessionLabel(userNameLabel);
    }

    @FXML
    private void handleSearch() {
        runSearch();
    }

    @FXML
    private void handleViewDashboard() {
        navigate(recipientsTable, "/com/foodbank/views/AdminDashboard.fxml");
    }

    @FXML
    private void handleViewDonor() {
        navigate(recipientsTable, "/com/foodbank/views/Landing.fxml");
    }

    @FXML
    private void handleViewItems() {
        navigate(recipientsTable, "/com/foodbank/views/ItemsDonated.fxml");
    }

    @FXML
    private void handleViewLunchMenu() {
        navigate(recipientsTable, "/com/foodbank/views/LunchMenu.fxml");
    }

    @FXML
    private void handleSignOut() {
        signOut(recipientsTable);
    }

    private void runSearch() {
        String nameQuery = recipientSearchField.getText() == null ? "" : recipientSearchField.getText().trim();
        LocalDate selectedDate = searchDatePicker.getValue();
        var results = FXCollections.observableArrayList(DatabaseHandler.searchRecipients(nameQuery, selectedDate));
        recipientsTable.setItems(results);
        recipientResultsLabel.setText(results.size() + " recipient records");
    }
}
