package com.foodbank.controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class NavigationHelper {
    private NavigationHelper() {
    }

    public static FXMLLoader changeScene(Stage stage, String resourcePath) throws IOException {
        double width = stage.getWidth();
        double height = stage.getHeight();

        FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(resourcePath));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(NavigationHelper.class.getResource("/styles/main.css").toExternalForm());
        root.applyCss();

        stage.setScene(scene);
        stage.setWidth(width);
        stage.setHeight(height);
        return loader;
    }
}
