package com.vsas.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;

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
}
