package com.foodbank.controllers;

public interface PageController {
    void refreshView();
    void updateSessionDisplay();
    void setMainLayoutController(MainLayoutController mainLayoutController);
}
