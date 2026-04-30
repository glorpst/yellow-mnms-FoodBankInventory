package com.foodbank.controllers;

import com.foodbank.SessionManager;
import com.foodbank.models.CategoryCatalog;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public abstract class AbstractPageController implements PageController {
    protected final SessionManager sessionManager = SessionManager.getInstance();

    protected void updateSessionLabel(Label userNameLabel) {
        userNameLabel.setText(sessionManager.getSessionDisplayText());
    }

    protected void navigate(Node sourceNode, String resourcePath) {
        Stage stage = (Stage) sourceNode.getScene().getWindow();
        try {
            FXMLLoader loader = NavigationHelper.changeScene(stage, resourcePath);
            Object controller = loader.getController();
            if (controller instanceof PageController pageController) {
                pageController.updateSessionDisplay();
                pageController.refreshView();
            }
        } catch (IOException exception) {
            showError("Navigation error", "Unable to navigate to the requested page.");
        }
    }

    protected boolean ensureAdminAccess() {
        if (!sessionManager.isAdmin()) {
            showError("Access denied", "Admin access is required for this page.");
            return false;
        }
        return true;
    }

    protected void signOut(Node sourceNode) {
        sessionManager.signOut();
        navigate(sourceNode, "/com/foodbank/views/SignInScreen.fxml");
    }

    protected void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected String buildCategorySummary() {
        var totals = com.foodbank.models.DatabaseHandler.getInventoryTotalsByCategory();
        StringBuilder summary = new StringBuilder();
        for (String category : CategoryCatalog.INVENTORY_CATEGORIES) {
            if (!summary.isEmpty()) {
                summary.append(" | ");
            }
            summary.append(category).append(": ").append(totals.getOrDefault(category, 0));
        }
        return summary.toString();
    }
}
