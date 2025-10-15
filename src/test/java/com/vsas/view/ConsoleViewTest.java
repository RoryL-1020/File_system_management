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

class ConsoleViewTest {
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
    void testShowMessage() {
        consoleView = new ConsoleView();
        consoleView.showMessage("Test message");
        assertTrue(outContent.toString().contains("[INFO] Test message"));
    }

    @Test
    void testShowError() {
        consoleView = new ConsoleView();
        consoleView.showError("Test error");
        assertTrue(outContent.toString().contains("[ERROR] Test error"));
    }

    @Test
    void testShowLoginView() {
        String input = "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.showLoginView();
        String output = outContent.toString();
        
        assertTrue(output.contains("=== Login ==="));
        assertTrue(output.contains("Login functionality to be implemented"));
    }

    @Test
    void testShowRegistrationView() {
        String input = "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleView = new ConsoleView();
        
        consoleView.showRegistrationView();
        String output = outContent.toString();
        
        assertTrue(output.contains("=== Registration ==="));
        assertTrue(output.contains("Registration functionality to be implemented"));
    }

    @Test
    void testGuestUserFunctionality() {
        consoleView = new ConsoleView();
        User guestUser = new User();
        guestUser.setFullName("Guest User");
        
        consoleView.setCurrentUser(guestUser);
        assertEquals(guestUser, consoleView.getCurrentUser());
        assertTrue(consoleView.getCurrentUser().isGuest());
    }

    @Test
    void testRegularUserFunctionality() {
        consoleView = new ConsoleView();
        User regularUser = new User("U001", "testuser", "test@example.com", "Test User");
        regularUser.setUserType(User.UserType.REGULAR);
        
        consoleView.setCurrentUser(regularUser);
        assertEquals(regularUser, consoleView.getCurrentUser());
        assertFalse(consoleView.getCurrentUser().isGuest());
        assertEquals(User.UserType.REGULAR, consoleView.getCurrentUser().getUserType());
    }
}
