package com.foodbank.controllers;
import com.foodbank.dao.DatabaseHandler;
import com.foodbank.models.FoodItem;
import com.foodbank.services.SessionManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class InventoryController {

    @FXML private TableView<FoodItem> donatedTable;
    @FXML private TableColumn<FoodItem, String> itemNameColumn;
    @FXML private TableColumn<FoodItem, String> categoryColumn;
    @FXML private TableColumn<FoodItem, Integer> quantityColumn;
    @FXML private TableColumn<FoodItem, String> expirationDateColumn;
    @FXML private Label itemCountLabel;
    @FXML private Label userNameLabel;
    @FXML private TextField itemNameField;


    private ObservableList<FoodItem> sessionItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
    itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
    categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
    quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
    expirationDateColumn.setCellValueFactory(new PropertyValueFactory<>("expirationDate"));

    ObservableList<FoodItem> items = DatabaseHandler.getAllFoodItems();

    donatedTable.setItems(items);
    itemCountLabel.setText(items.size() + " items");
}


    public void setUserName(String name) {
        userNameLabel.setText(name);
    }
    @FXML
    private void handleGoBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/foodbank/views/Adminpg.fxml"));
            Parent root = loader.load();

            AdminpgController controller = loader.getController();
            controller.setUserName(SessionManager.getInstance().getCurrentUserName());

            Stage stage = (Stage) donatedTable.getScene().getWindow();
            double width = stage.getWidth();
            double height = stage.getHeight();
            stage.setScene(new Scene(root));
            stage.setWidth(width);
            stage.setHeight(height);
            stage.show();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSignOut(ActionEvent event){
		try {
			FXMLLoader loader = new FXMLLoader(
					getClass().getResource("/com/foodbank/views/SignInScreen.fxml"));
			Parent root = loader.load();

			SignInController controller = loader.getController();
			controller.setUserName(SessionManager.getInstance().getCurrentUserName());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            double width = stage.getWidth();
			double height = stage.getHeight();
			stage.setScene(new Scene(root));
			stage.setWidth(width);
			stage.setHeight(height);
			stage.show();

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
