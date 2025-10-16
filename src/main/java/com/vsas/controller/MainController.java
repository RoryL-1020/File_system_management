package com.vsas.controller;

import com.vsas.view.MainView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private MainView mainView;

    public MainController() {
       this.mainView = new ConsoleView();
       logger.info("Maincontroller initialized with Consoleview");
    }

    public void start() {
        logger.info("MainController starting...");
        
        // TODO: Implement main application logic
        System.out.println("Welcome to Virtual Scroll Access System (VSAS)");
        System.out.println("This is a placeholder. Team members should implement the actual logic.");
        
        // Placeholder for main menu
        mainView.display();
    }

    private void showMainMenu() {
        System.out.println("\n=== VSAS Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. Exit");
        System.out.println("=====================");
        
        // TODO: Implement menu handling
    }
}
