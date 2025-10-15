package com.vsas.view;

public interface MainView {
    void display();
    void showLoginView();
    void showRegistrationView();
    void showMainMenu();
    void showMessage(String message);
    void showError(String error);
}
