package com.foodbank.controllers;

import com.foodbank.services.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class SignInController {

    @FXML
    private TextField nameField;

    @FXML
    private Label userNameLabel;

    @FXML
    private void handleSignIn() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            nameField.setStyle(nameField.getStyle() +
                    "; -fx-border-color: red;");
            return;
        }

        if(!("admin".equals(name))){
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/foodbank/views/Landing.fxml"));
                Parent root = loader.load();

                // Get the donor controller and pass the name
                LandingController landingController = loader.getController();
                SessionManager.getInstance().setCurrentUserName(name);
                landingController.setUserName(name);

                Stage stage = (Stage) nameField.getScene().getWindow();
                double width = stage.getWidth();
                double height = stage.getHeight();
                stage.setScene(new Scene(root));
                stage.setWidth(width);
                stage.setHeight(height);
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
            
        }else{
            try{
                FXMLLoader adminloader = new FXMLLoader(
                            getClass().getResource("/com/foodbank/views/Adminpg.fxml"));
                Parent root = adminloader.load();
                
                AdminpgController AdminpgController = adminloader.getController();
                SessionManager.getInstance().setCurrentUserName(name);
                AdminpgController.setUserName(name);

                Stage stage = (Stage) nameField.getScene().getWindow();
                double width = stage.getWidth();
                double height = stage.getHeight();
                stage.setScene(new Scene(root));
                stage.setWidth(width);
                stage.setHeight(height);
                stage.show();


            } catch(Exception e){
                e.printStackTrace();
            }
        }

    }
    public void setUserName(String name) {
        userNameLabel.setText(name);
    }
}
