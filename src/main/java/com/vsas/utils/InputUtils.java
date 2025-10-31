
package com.vsas.utils;

import java.io.Console;
import java.util.Scanner;

public class InputUtils {
    private InputUtils() {}

    public static String readPassword(Scanner scanner, String prompt) {
        Console c = System.console();
        if (c != null) {
            char[] chars = c.readPassword("%s", prompt);
            return chars == null ? "" : new String(chars);
        } else {
            System.out.println(prompt + "(input not hidden here)");
            return scanner.nextLine();
        }
    }
}
