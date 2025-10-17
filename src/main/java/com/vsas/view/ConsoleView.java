package com.vsas.view;

import com.vsas.model.User;
import java.util.Scanner;

public class ConsoleView implements MainView {
    private Scanner scanner;
    private User currentUser;
    private boolean running;

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    @Override
    public void display() {
        showWelcomeMessage();
        while (running) {
            if (currentUser == null || currentUser.isGuest()) {
                showGuestMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showWelcomeMessage() {
        System.out.println("================================================");
        System.out.println("    Virtual Scroll Access System (VSAS)");
        System.out.println("         Welcome to the Library of Agility");
        System.out.println("================================================\n");
    }

    @Override
    public void showLoginView() {
        System.out.println("\n=== Login ===");
        System.out.println("(Login functionality to be implemented by Developer)");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    @Override
    public void showRegistrationView() {
        System.out.println("\n=== Registration ===");
        System.out.println("(Registration functionality to be implemented by Scrum Master)");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    @Override
    public void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("User: " + currentUser.getFullName() + " [" + currentUser.getUserType() + "]");
        System.out.println("1. View Scrolls");
        System.out.println("2. Upload Scroll");
        System.out.println("3. My Scrolls");
        System.out.println("4. My Profile");
        System.out.println("5. Logout");
        System.out.println("6. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine();
        handleMainMenuChoice(choice);
    }

    private void showGuestMenu() {
        System.out.println("\n=== VSAS Main Menu ===");
        if (currentUser != null) {
            System.out.println("Status: Guest User");
        }
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. View Scrolls (Guest)");
        System.out.println("5. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine();
        handleGuestMenuChoice(choice);
    }

    private void handleGuestMenuChoice(String choice) {
        switch (choice) {
            case "1":
                showLoginView();
                break;
            case "2":
                showRegistrationView();
                break;
            case "3":
                browseAsGuest();
                break;
            case "4":
                if (currentUser != null && currentUser.isGuest()) {
                    viewScrollsAsGuest();
                } else {
                    showMessage("Please browse as guest first!");
                }
                break;
            case "5":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    private void handleMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                viewScrolls();
                break;
            case "2":
                uploadScroll();
                break;
            case "3":
                myScrolls();
                break;
            case "4":
                myProfile();
                break;
            case "5":
                logout();
                break;
            case "6":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    private void browseAsGuest() {
        currentUser = new User();
        currentUser.setFullName("Guest User");
        showMessage("You are now browsing as a guest. You can view scrolls but cannot upload or download.");
    }

    private void viewScrollsAsGuest() {
        System.out.println("\n=== View Scrolls (Guest Mode) ===");
        System.out.println("Scroll listing will be implemented in Sprint 2.");
        System.out.println("As a guest, you can only preview scrolls.");
        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    private void viewScrolls() {
        System.out.println("\n=== View Scrolls ===");
        System.out.println("Full scroll functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void uploadScroll() {
        System.out.println("\n=== Upload Scroll ===");
        System.out.println("Upload functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void myScrolls() {
        System.out.println("\n=== My Scrolls ===");
        System.out.println("My scrolls functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void myProfile() {
        System.out.println("\n=== My Profile ===");
        System.out.println("Profile functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void logout() {
        currentUser = null;
        showMessage("You have been logged out successfully.");
    }

    private void exitApplication() {
        showMessage("Thank you for using VSAS. Goodbye!");
        running = false;
    }

    @Override
    public void showMessage(String message) {
        System.out.println("\n[INFO] " + message);
    }

    @Override
    public void showError(String error) {
        System.out.println("\n[ERROR] " + error);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
