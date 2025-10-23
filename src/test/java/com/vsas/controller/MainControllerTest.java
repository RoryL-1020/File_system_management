package com.vsas.controller;

import com.vsas.model.User;
import com.vsas.service.UserService;
import com.vsas.view.ConsoleView;
import com.vsas.view.MainView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MainControllerTest {
    private MainController mainController;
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
    void testMainControllerCreation() {
        mainController = new MainController();
        assertNotNull(mainController);
    }

    @Test
    void testStartMethod() {
        // Provide input to exit immediately (option 4)
        String input = "4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        
        // Verify expected output
        assertTrue(output.contains("Welcome to Virtual Scroll Access System"));
        assertTrue(output.contains("VSAS Main Menu"));
        assertTrue(output.contains("1. Login"));
        assertTrue(output.contains("2. Register"));
        assertTrue(output.contains("3. Browse as Guest"));
        assertTrue(output.contains("4. Exit"));
        assertTrue(output.contains("Thank you for using VSAS"));
    }

    @Test
    void testStartMethodWithNoInput() {
        // Provide empty input to test no input scenario
        String input = "";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        
        // Verify expected output
        assertTrue(output.contains("Welcome to Virtual Scroll Access System"));
        assertTrue(output.contains("No input available. Exiting..."));
    }

    @Test
    void testStartMethodWithInvalidChoice() {
        // Provide invalid choice then exit
        String input = "5\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        
        // Verify expected output
        assertTrue(output.contains("Welcome to Virtual Scroll Access System"));
        assertTrue(output.contains("Invalid choice. Please try again."));
        assertTrue(output.contains("Thank you for using VSAS"));
    }

    @Test
    void testHandleLoginFlow() {
        // Arrange - provide input for login then exit
        String input = "1\ntestuser\ntestpass\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        
        // Act
        mainController.start();
        
        // Assert - just verify the login prompt appears
        String output = outContent.toString();
        assertTrue(output.contains("=== Login ==="));
        assertTrue(output.contains("Username:"));
        assertTrue(output.contains("Password:"));
    }

    @Test
    void testHandleRegisterFlow() {
        String input = "2\nnewuser\nPassword123!\nuser@example.com\n0412345678\nNew User\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("=== Register ==="));
        assertTrue(output.contains("Username:"));
        assertTrue(output.contains("Password:"));
        assertTrue(output.contains("Email:"));
        assertTrue(output.contains("Phone:"));
        assertTrue(output.contains("Full name:"));
    }

    @Test
    void testHandleRegisterWithInvalidEmail() {
        String input = "2\ntestuser3\nPassword123!\nbademail\nuser@example.com\n0412345678\nTest User\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("=== Register ==="));
        assertTrue(output.contains("Invalid email"));
    }

    @Test
    void testHandleRegisterWithInvalidPhone() {
        String input = "2\ntestuser4\nPassword123!\nuser@example.com\n123\n0412345678\nTest User\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("=== Register ==="));
        assertTrue(output.contains("Invalid phone"));
    }

    @Test
    void testHandleRegisterWithEmptyUsername() {
        String input = "2\n\ntestuser5\nPassword123!\nuser@example.com\n0412345678\nTest User\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        mainController.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("Username cannot be empty"));
    }

    @Test
    void testHandleGuest() {
        // Arrange - guest option then exit immediately
        String input = "3\n4\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        mainController = new MainController();
        
        // Act
        mainController.start();
        
        // Assert
        String output = outContent.toString();
        assertTrue(output.contains("=== Browse as Guest ==="));
        assertTrue(output.contains("You are now browsing as Guest. Limited access mode."));
    }
}
