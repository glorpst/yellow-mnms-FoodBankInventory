package com.foodbank;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import com.foodbank.models.DatabaseHandler;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
		DatabaseHandler.initializeDatabase();
        DatabaseHandler.initializeRequestList();

		FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/foodbank/views/SignInScreen.fxml"));
		Parent root = loader.load();

		var scene = new Scene(root, 640, 480);
		stage.setTitle("Food Bank Inventory System");
        stage.setScene(scene);
		stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}
