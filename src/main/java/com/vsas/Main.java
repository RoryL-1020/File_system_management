package com.vsas;

import com.vsas.controller.MainController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Virtual Scroll Access System (VSAS)...");
        
        try {
            MainController controller = new MainController();
            controller.start();
        } catch (Exception e) {
            logger.error("Failed to start VSAS: ", e);
            System.exit(1);
        }
    }
}
