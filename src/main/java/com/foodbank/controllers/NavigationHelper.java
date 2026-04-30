package com.foodbank.controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public final class NavigationHelper {
    private NavigationHelper() {
    }

    public static FXMLLoader loadScene(Stage stage, String resourcePath) throws IOException {
        double width = stage.getWidth();
        double height = stage.getHeight();

        FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(resourcePath));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(NavigationHelper.class.getResource("/styles/main.css").toExternalForm());
        root.applyCss();
        root.setOpacity(0);

        stage.setScene(scene);
        stage.setWidth(width);
        stage.setHeight(height);

        FadeTransition fade = new FadeTransition(Duration.millis(180), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        return loader;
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
