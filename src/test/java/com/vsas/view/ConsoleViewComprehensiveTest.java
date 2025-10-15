package com.vsas.view;

import com.vsas.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleViewComprehensiveTest {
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
    void testBrowseAsGuest() {
        String input = "3\n5\n"; // Browse as Guest, then Exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        // Start display in a separate thread to avoid blocking
        Thread displayThread = new Thread(() -> consoleView.display());
        displayThread.start();
        
        // Give it time to process
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        String output = outContent.toString();
        assertTrue(output.contains("Virtual Scroll Access System"));
        assertTrue(output.contains("Browse as Guest"));
    }

    @Test
    void testGuestViewScrolls() {
        String input = "3\n4\n\n5\n"; // Browse as Guest, View Scrolls, Enter, Exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        Thread displayThread = new Thread(() -> consoleView.display());
        displayThread.start();
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        String output = outContent.toString();
        assertTrue(output.contains("browsing as a guest"));
        assertTrue(output.contains("View Scrolls (Guest Mode)"));
    }

    @Test
    void testMainMenuDisplay() {
        // Provide enough input for menu and subsequent action
        String input = "1\n\n6\n"; // View scrolls, press enter, then exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        // Set a regular user
        User regularUser = new User("U001", "testuser", "test@example.com", "Test User");
        regularUser.setUserType(User.UserType.REGULAR);
        consoleView.setCurrentUser(regularUser);
        
        consoleView.showMainMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Main Menu"));
        assertTrue(output.contains("Test User"));
        assertTrue(output.contains("[REGULAR]"));
        assertTrue(output.contains("View Scrolls"));
    }

    @Test
    void testMenuOptionsExecution() {
        // Test logout option
        String input = "5\n"; // Logout
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        User user = new User("U001", "testuser", "test@example.com", "Test User");
        user.setUserType(User.UserType.REGULAR);
        consoleView.setCurrentUser(user);
        
        assertNotNull(consoleView.getCurrentUser());
        
        consoleView.showMainMenu();
        
        assertNull(consoleView.getCurrentUser());
        String output = outContent.toString();
        assertTrue(output.contains("logged out successfully"));
    }

    @Test
    void testInvalidMenuOption() {
        String input = "99\n6\n"; // Invalid option, then exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        User user = new User("U001", "testuser", "test@example.com", "Test User");
        user.setUserType(User.UserType.REGULAR);
        consoleView.setCurrentUser(user);
        
        consoleView.showMainMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid option"));
    }

    @Test
    void testExitApplication() {
        String input = "5\n"; // Exit
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        Thread displayThread = new Thread(() -> consoleView.display());
        displayThread.start();
        
        try {
            Thread.sleep(100);
            displayThread.join(200); // Should exit quickly
        } catch (InterruptedException e) {
            // Ignore
        }
        
        String output = outContent.toString();
        assertTrue(output.contains("Thank you for using VSAS"));
        assertFalse(displayThread.isAlive());
    }

    @Test
    void testGuestCannotAccessRestrictedFeatures() {
        String input = "4\n\n5\n"; // Try to view scrolls without browsing as guest first
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        Thread displayThread = new Thread(() -> consoleView.display());
        displayThread.start();
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        String output = outContent.toString();
        assertTrue(output.contains("Please browse as guest first!"));
    }

    @Test
    void testLogoutFunctionality() {
        String input = "5\n"; // Logout
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        User user = new User("U001", "testuser", "test@example.com", "Test User");
        consoleView.setCurrentUser(user);
        
        assertNotNull(consoleView.getCurrentUser());
        
        consoleView.showMainMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("logged out successfully"));
    }
}
