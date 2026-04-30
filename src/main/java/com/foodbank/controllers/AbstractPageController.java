package com.foodbank.controllers;

import com.foodbank.SessionManager;
import com.foodbank.models.CategoryCatalog;
import javafx.scene.control.Alert;

public abstract class AbstractPageController implements PageController {
    protected final SessionManager sessionManager = SessionManager.getInstance();
    protected MainLayoutController mainLayoutController;

    @Override
    public void setMainLayoutController(MainLayoutController mainLayoutController) {
        this.mainLayoutController = mainLayoutController;
    }

    @Override
    public void updateSessionDisplay() {
        if (mainLayoutController != null) {
            mainLayoutController.updateSessionDisplay();
        }
    }

    protected boolean ensureAdminAccess() {
        if (!sessionManager.isAdmin()) {
            showError("Access denied", "Admin access is required for this action.");
            return false;
        }
        return true;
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
