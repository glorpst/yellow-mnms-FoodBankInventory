package com.foodbank;

import com.foodbank.models.DatabaseHandler;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseHandler.initializeDatabase();
        Parent root = FXMLLoader.load(getClass().getResource("/com/foodbank/views/SignInScreen.fxml"));
        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        root.applyCss();

        stage.setTitle("Food Bank Inventory System");
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
