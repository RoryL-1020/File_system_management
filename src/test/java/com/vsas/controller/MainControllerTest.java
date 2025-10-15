package com.vsas.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

class MainControllerTest {
    private MainController mainController;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
        mainController = new MainController();
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    void testMainControllerCreation() {
        assertNotNull(mainController);
    }

    @Test
    void testStartMethod() {
        mainController.start();
        
        String output = outContent.toString();
        
        // Verify expected output
        assertTrue(output.contains("Welcome to Virtual Scroll Access System"));
        assertTrue(output.contains("VSAS Main Menu"));
        assertTrue(output.contains("1. Login"));
        assertTrue(output.contains("2. Register"));
        assertTrue(output.contains("3. Browse as Guest"));
        assertTrue(output.contains("4. Exit"));
    }
}
