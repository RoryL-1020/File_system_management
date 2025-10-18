package com.vsas.controller;

import com.vsas.model.User;
import com.vsas.repository.InMemoryUserRepository;
import com.vsas.repository.UserRepository;
import com.vsas.service.UserService;
import com.vsas.utils.InputUtils;
import com.vsas.view.ConsoleView;
import com.vsas.view.MainView;
import com.vsas.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;
import java.util.UUID;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private MainView mainView;
    private UserService userService;
    private final Scanner scanner = new Scanner(System.in);

    public MainController() {
        this.mainView = new ConsoleView();

        // init UserService
        UserRepository repo = new InMemoryUserRepository();
        this.userService = new UserService(repo);

        logger.info("MainController initialized successfully.");
    }

    public void start() {
        logger.info("MainController starting...");
        System.out.println("Welcome to Virtual Scroll Access System (VSAS)");

        boolean running = true;
        while (running) {
            showMainMenu();
            System.out.print("Enter your choice: ");
            
            // Check if input is available
            if (!scanner.hasNextLine()) {
                System.out.println("No input available. Exiting...");
                break;
            }
            
            String choice = scanner.nextLine().trim();
            running = handleMenuChoice(choice);
        }

        System.out.println("Thank you for using VSAS. Goodbye!");
        logger.info("MainController stopped.");
    }

    private void showMainMenu() {
        System.out.println("\n=== VSAS Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. Exit");
        System.out.println("=====================");
    }

    // Implement menu handling
    private boolean handleMenuChoice(String choice) {
        switch (choice) {
            case "1" -> handleLogin();
            case "2" -> handleRegister();
            case "3" -> handleGuest();
            case "4" -> {
                return false;
            }
            default -> System.out.println("Invalid choice. Please try again.");
        }
        return true;
    }

    private void handleLogin() {
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        String password = InputUtils.readPassword(scanner, "Password: ");

        try {
            User user = userService.login(username, password);
            mainView.showMessage("Login successful! Welcome, " + user.getFullName());
        } catch (Exception e) {
            mainView.showError("Login failed: " + e.getMessage());
        }
    }

//    private void handleRegister() {
//        System.out.println("\n=== Register ===");
//        System.out.print("Username: ");
//        String username = scanner.nextLine().trim();
//        String password = InputUtils.readPassword(scanner, "Password: ");
//        System.out.print("Email: ");
//        String email = scanner.nextLine().trim();
//        if (!ValidationUtils.isValidEmail(email)) { mainView.showError("Invalid email, e.g. name@example.com"); return; }
//        System.out.print("Phone: ");
//        String phone = scanner.nextLine().trim();
//        if (!ValidationUtils.isValidPhone(phone)) { mainView.showError("Invalid phone: optional '+' + digits, length 7-15"); return; }
//        System.out.print("Full name: ");
//        String fullName = scanner.nextLine().trim();
//
//        try {
//            User newUser = userService.register(username, password, email, phone, fullName, UUID.randomUUID().toString());
//            mainView.showMessage("Registered successfully! Welcome, " + newUser.getFullName());
//        } catch (Exception e) {
//            mainView.showError("Registration failed: " + e.getMessage());
//        }
//    }
private void handleRegister() {
    System.out.println("\n=== Register ===");

    //username
    String username;
    while (true) {
        System.out.print("Username: ");
        username = scanner.nextLine().trim();
        if (!username.isEmpty()) break;
        mainView.showError("Username cannot be empty.");
    }

    // password
    String password;
    while (true) {
        password = InputUtils.readPassword(scanner, "Password: ");
        if (!password.isBlank()) break;
        mainView.showError("Password cannot be empty.");
    }

    // email
    String email;
    while (true) {
        System.out.print("Email: ");
        email = scanner.nextLine().trim();
        if (ValidationUtils.isValidEmail(email)) break;
        mainView.showError("Invalid email. Example: name@example.com");
    }

    //phone
    String phone;
    while (true) {
        System.out.print("Phone: ");
        phone = scanner.nextLine().trim();
        if (ValidationUtils.isValidPhone(phone)) break;
        mainView.showError("Invalid phone.");
    }

    // full name
    System.out.print("Full name: ");
    String fullName = scanner.nextLine().trim();

    try {
        User newUser = userService.register(username, password, email, phone, fullName, UUID.randomUUID().toString());
        mainView.showMessage("Registered successfully!" + (newUser.getFullName() == null ? newUser.getUsername() : newUser.getFullName()));
    } catch (Exception e) {
        mainView.showError("Registration failed: " + e.getMessage());
    }
}


    private void handleGuest() {
        System.out.println("\n=== Browse as Guest ===");
        User guest = new User();
        guest.setFullName("Guest User");
        ((ConsoleView) mainView).setCurrentUser(guest);
        mainView.showMessage("You are now browsing as Guest. Limited access mode.");
        // Start the ConsoleView display loop
        try {
            mainView.display();
        } catch (Exception e) {
            // Handle any exceptions during display (e.g., in test environment)
            logger.warn("Display loop ended: {}", e.getMessage());
        }
    }
}
