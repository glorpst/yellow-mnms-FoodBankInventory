package com.foodbank.controllers;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.ExpirationStatus;
import com.foodbank.models.FoodItem;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

public class AnalyticsController extends AbstractPageController {

    @FXML private Label analyticsSummaryLabel;
    @FXML private BarChart<String, Number> categoryBarChart;
    @FXML private PieChart freshnessPieChart;

    @FXML
    public void initialize() {
    }

    @Override
    public void refreshView() {
        analyticsSummaryLabel.setText(buildCategorySummary());
        refreshCategoryChart();
        refreshFreshnessChart();
    }

    private void refreshCategoryChart() {
        categoryBarChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : DatabaseHandler.getInventoryTotalsByCategory().entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        categoryBarChart.getData().add(series);
    }

    private void refreshFreshnessChart() {
        List<FoodItem> allItems = DatabaseHandler.getAllInventory();
        int fresh = 0, expiringSoon = 0, expired = 0;
        for (FoodItem item : allItems) {
            ExpirationStatus status = computeStatus(item.getExpirationDate());
            switch (status) {
                case FRESH -> fresh++;
                case EXPIRING_SOON -> expiringSoon++;
                case EXPIRED -> expired++;
            }
        }

        freshnessPieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Fresh (" + fresh + ")", Math.max(fresh, 0)),
                new PieChart.Data("Expiring Soon (" + expiringSoon + ")", Math.max(expiringSoon, 0)),
                new PieChart.Data("Expired (" + expired + ")", Math.max(expired, 0))
        ));
    }

    private ExpirationStatus computeStatus(String expirationDate) {
        if (expirationDate == null || expirationDate.isBlank()) return ExpirationStatus.FRESH;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expirationDate));
        if (days < 0) return ExpirationStatus.EXPIRED;
        if (days <= 14) return ExpirationStatus.EXPIRING_SOON;
        return ExpirationStatus.FRESH;
    }
}
