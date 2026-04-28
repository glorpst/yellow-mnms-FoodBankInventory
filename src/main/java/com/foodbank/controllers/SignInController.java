package com.foodbank.controllers;

import com.foodbank.SessionManager;
import com.foodbank.models.UserRole;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class SignInController {
    private static final String ADMIN_PASSWORD = "admin123";

    @FXML
    private TextField nameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label userNameLabel;

    @FXML
    private void handleSignIn() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().trim();

        if (name.isEmpty()) {
            showError("Please enter your full name to continue.");
            return;
        }

        SessionManager sessionManager = SessionManager.getInstance();
        Stage stage = (Stage) nameField.getScene().getWindow();
        try {
            if (!password.isEmpty()) {
                if (!ADMIN_PASSWORD.equals(password)) {
                    showError("Admin password is incorrect.");
                    return;
                }
                sessionManager.signIn(name, UserRole.ADMIN);
                FXMLLoader loader = NavigationHelper.changeScene(stage, "/com/foodbank/views/AdminDashboard.fxml");
                PageController controller = loader.getController();
                controller.updateSessionDisplay();
                controller.refreshView();
            } else {
                sessionManager.signIn(name, UserRole.STAFF);
                FXMLLoader loader = NavigationHelper.changeScene(stage, "/com/foodbank/views/Landing.fxml");
                PageController controller = loader.getController();
                controller.updateSessionDisplay();
                controller.refreshView();
            }
        } catch (IOException exception) {
            showError("Unable to open the requested page.");
        }
    }

    @FXML
    public void initialize() {
        userNameLabel.setText(SessionManager.getInstance().getSessionDisplayText());
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Sign-in error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
