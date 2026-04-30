package com.foodbank.controllers;

import com.foodbank.SessionManager;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public class MainLayoutController {

    @FXML private VBox sidebarBox;
    @FXML private Label navLabel;
    @FXML private Button toggleSidebarButton;
    @FXML private Button dashboardBtn;
    @FXML private Button inventoryBtn;
    @FXML private Button addItemBtn;
    @FXML private Button analyticsBtn;
    @FXML private Button lunchMenuBtn;
    @FXML private Button recipientsBtn;
    @FXML private Label userNameLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private StackPane contentHost;

    private final SessionManager sessionManager = SessionManager.getInstance();
    private final Map<AppPage, Button> sidebarButtons = new EnumMap<>(AppPage.class);
    private PageController currentController;
    private AppPage currentPage;
    private boolean sidebarCollapsed = false;

    @FXML
    public void initialize() {
        sidebarButtons.put(AppPage.DASHBOARD, dashboardBtn);
        sidebarButtons.put(AppPage.INVENTORY, inventoryBtn);
        sidebarButtons.put(AppPage.ADD_ITEM, addItemBtn);
        sidebarButtons.put(AppPage.ANALYTICS, analyticsBtn);
        sidebarButtons.put(AppPage.LUNCH_MENU, lunchMenuBtn);
        sidebarButtons.put(AppPage.RECIPIENTS, recipientsBtn);

        initializeSidebarButton(dashboardBtn, Color.web("#5cb85c"));
        initializeSidebarButton(inventoryBtn, Color.web("#3b9aca"));
        initializeSidebarButton(addItemBtn, Color.web("#7acc7a"));
        initializeSidebarButton(analyticsBtn, Color.web("#e07c1a"));
        initializeSidebarButton(lunchMenuBtn, Color.web("#c47ccc"));
        initializeSidebarButton(recipientsBtn, Color.web("#5cc8c8"));
    }

    private void initializeSidebarButton(Button button, Color color) {
        Rectangle marker = new Rectangle(3, 16, color);
        marker.setArcWidth(2);
        marker.setArcHeight(2);
        button.setGraphic(marker);
        button.setGraphicTextGap(10);
    }

    public void showPage(AppPage page) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(page.getFxmlPath()));
            Node content = loader.load();
            Object rawController = loader.getController();
            if (rawController instanceof PageController pageController) {
                pageController.setMainLayoutController(this);
                pageController.refreshView();
                currentController = pageController;
            }
            content.setOpacity(0);
            contentHost.getChildren().setAll(content);
            FadeTransition fade = new FadeTransition(Duration.millis(180), content);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
            pageSubtitleLabel.setText(page.getTitle());
            updateActiveButton(page);
            currentPage = page;
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Navigation error");
            alert.setContentText("Unable to load page: " + page.getTitle());
            alert.showAndWait();
        }
    }

    public void updateSessionDisplay() {
        userNameLabel.setText(sessionManager.getSessionDisplayText());
    }

    public String getTopSearchText() {
        return "";
    }

    public Label getTopSearchField() {
        return null;
    }

    @FXML
    private void handleToggleSidebar() {
        sidebarCollapsed = !sidebarCollapsed;
        if (sidebarCollapsed) {
            sidebarBox.setPrefWidth(88);
            navLabel.setVisible(false);
            toggleSidebarButton.setText("›");
            for (Button btn : sidebarButtons.values()) {
                btn.getProperties().put("savedText", btn.getText());
                btn.setText("");
            }
        } else {
            sidebarBox.setPrefWidth(228);
            navLabel.setVisible(true);
            toggleSidebarButton.setText("☰");
            for (Button btn : sidebarButtons.values()) {
                String saved = (String) btn.getProperties().get("savedText");
                if (saved != null) {
                    btn.setText(saved);
                }
            }
        }
    }

    @FXML
    private void handleNavigateDashboard() {
        showPage(AppPage.DASHBOARD);
    }

    @FXML
    private void handleNavigateInventory() {
        showPage(AppPage.INVENTORY);
    }

    @FXML
    private void handleNavigateAddItem() {
        showPage(AppPage.ADD_ITEM);
    }

    @FXML
    private void handleNavigateAnalytics() {
        showPage(AppPage.ANALYTICS);
    }

    @FXML
    private void handleNavigateLunchMenu() {
        showPage(AppPage.LUNCH_MENU);
    }

    @FXML
    private void handleNavigateRecipients() {
        showPage(AppPage.RECIPIENTS);
    }

    @FXML
    private void handleSignOut() {
        sessionManager.signOut();
        Stage stage = (Stage) contentHost.getScene().getWindow();
        try {
            NavigationHelper.loadScene(stage, "/com/foodbank/views/SignInScreen.fxml");
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Sign-out error");
            alert.setContentText("Unable to return to the sign-in screen.");
            alert.showAndWait();
        }
    }

    private void updateActiveButton(AppPage activePage) {
        for (Map.Entry<AppPage, Button> entry : sidebarButtons.entrySet()) {
            Button btn = entry.getValue();
            btn.getStyleClass().remove("sidebar-button-active");
            if (entry.getKey() == activePage) {
                btn.getStyleClass().add("sidebar-button-active");
            }
        }
    }
}
