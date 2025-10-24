package com.vsas.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vsas.model.User;

class ConsoleViewIntegrationTest {
    private ConsoleView consoleView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void testCompleteGuestUserFlow() {
        // Complete flow: Start -> Browse as Guest -> View Scrolls -> Exit
        String input = "3\n4\n\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.display();
        
        String output = outContent.toString();
        
        // Verify all expected outputs
        assertTrue(output.contains("Virtual Scroll Access System"));
        assertTrue(output.contains("Welcome to the Library of Agility"));
        assertTrue(output.contains("Browse as Guest"));
        assertTrue(output.contains("You are now browsing as a guest"));
        assertTrue(output.contains("View Scrolls (Guest Mode)"));
        assertTrue(output.contains("Scroll service not available"));
        assertTrue(output.contains("Thank you for using VSAS"));
    }

    @Test
    void testLoggedInUserFlow() {
        // Flow: Set user -> View scrolls -> Upload -> My scrolls -> Profile -> Logout -> Exit
        String input = "1\n\n2\n\n3\n\n4\n\n5\n6\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        // Pre-set a logged-in user
        User user = new User("U001", "testuser", "test@example.com", "Test User");
        user.setUserType(User.UserType.REGULAR);
        consoleView.setCurrentUser(user);
        
        // Execute main menu operations
        consoleView.showMainMenu();
        
        String output = outContent.toString();
        
        // Verify menu was shown
        assertTrue(output.contains("Main Menu"));
        assertTrue(output.contains("Test User"));
        assertTrue(output.contains("[REGULAR]"));
        
        // Verify menu options are shown
        assertTrue(output.contains("View Scrolls"));
        assertTrue(output.contains("Upload Scroll"));
    }

    @Test
    void testAllGuestMenuOptions() {
        // Test all guest menu options: Login -> Register -> Guest -> Exit
        String input = "1\n\n2\n\n3\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.display();
        
        String output = outContent.toString();
        
        // Verify all menu options were accessed
        assertTrue(output.contains("=== Login ==="));
        assertTrue(output.contains("Login functionality to be implemented"));
        assertTrue(output.contains("=== Registration ==="));
        assertTrue(output.contains("Registration functionality to be implemented"));
        assertTrue(output.contains("You are now browsing as a guest"));
        assertTrue(output.contains("Thank you for using VSAS"));
    }

    @Test
    void testInvalidGuestMenuOption() {
        // Test invalid option handling
        String input = "99\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.display();
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid option"));
    }

    @Test
    void testUserTypeTransitions() {
        consoleView = new ConsoleView();
        
        // Test guest user
        User guestUser = new User();
        guestUser.setFullName("Guest");
        consoleView.setCurrentUser(guestUser);
        assertTrue(consoleView.getCurrentUser().isGuest());
        
        // Test regular user
        User regularUser = new User("U002", "regular", "regular@test.com", "Regular User");
        regularUser.setUserType(User.UserType.REGULAR);
        consoleView.setCurrentUser(regularUser);
        assertFalse(consoleView.getCurrentUser().isGuest());
        assertFalse(consoleView.getCurrentUser().isAdmin());
        
        // Test admin user
        User adminUser = new User("A001", "admin", "admin@test.com", "Admin User");
        adminUser.setUserType(User.UserType.ADMIN);
        consoleView.setCurrentUser(adminUser);
        assertTrue(consoleView.getCurrentUser().isAdmin());
        assertFalse(consoleView.getCurrentUser().isGuest());
    }

    @Test
    void testGuestRestrictions() {
        // Test that guest cannot access certain features
        String input = "4\n\n5\n"; // Try to view scrolls without being guest, then exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.display();
        
        String output = outContent.toString();
        assertTrue(output.contains("Please browse as guest first!"));
    }

    @Test
    void testMainMenuAllOptions() {
        // Test all main menu options for logged-in user
        String[] inputs = {
            "1\n\n", // View Scrolls
            "2\n\n", // Upload Scroll
            "3\n\n", // My Scrolls
            "4\n\n", // My Profile
            "99\n", // Invalid option
            "5\n"   // Logout
        };
        
        for (int i = 0; i < inputs.length; i++) {
            setUp(); // Reset streams
            
            System.setIn(new ByteArrayInputStream(inputs[i].getBytes()));
            consoleView = new ConsoleView();
            
            User user = new User("U001", "test", "test@test.com", "Test User");
            user.setUserType(User.UserType.REGULAR);
            consoleView.setCurrentUser(user);
            
            consoleView.showMainMenu();
            
            String output = outContent.toString();
            assertTrue(output.contains("Main Menu"));
            
            if (i == 4) { // Invalid option
                assertTrue(output.contains("Invalid option"));
            } else if (i == 5) { // Logout
                assertTrue(output.contains("logged out"));
            }
            
            restoreStreams();
        }
    }
}
