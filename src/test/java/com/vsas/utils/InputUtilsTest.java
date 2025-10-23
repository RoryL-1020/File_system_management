package com.vsas.utils;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;

class InputUtilsTest {

    @Test
    void testReadPasswordWithScanner() {
        String input = "testPassword123\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        String password = InputUtils.readPassword(scanner, "Enter password: ");
        
        assertEquals("testPassword123", password);
    }

    @Test
    void testReadPasswordWithEmptyInput() {
        String input = "\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        String password = InputUtils.readPassword(scanner, "Enter password: ");
        
        assertEquals("", password);
    }

    @Test
    void testReadPasswordWithSpecialCharacters() {
        String input = "Pass@#$%123!\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        String password = InputUtils.readPassword(scanner, "Password: ");
        
        assertEquals("Pass@#$%123!", password);
    }
}

