package com.vsas.controller;

import java.util.Scanner;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vsas.model.Scroll;
import com.vsas.model.User;
import com.vsas.repository.InMemoryScrollRepository;
import com.vsas.repository.ScrollRepository;
import com.vsas.repository.UserRepository;
import com.vsas.service.ScrollService;
import com.vsas.service.UserService;
import com.vsas.utils.InputUtils;
import com.vsas.utils.ValidationUtils;
import com.vsas.view.ConsoleView;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private ConsoleView consoleView;
    private UserService userService;
    private ScrollService scrollService;
    private final Scanner scanner = new Scanner(System.in);  // 用于读取用户输入

    // 构造函数 - 初始化所有东西
    public MainController() {
        this.consoleView = new ConsoleView();

        // 初始化UserService - 用JSON文件存储（带hash密码）
        UserRepository userRepo = new com.vsas.repository.JsonUserRepository();
        this.userService = new UserService(userRepo);
        
        // 初始化ScrollService - Sprint 2新加的
        ScrollRepository scrollRepo = new InMemoryScrollRepository();
        this.scrollService = new ScrollService(scrollRepo);
        
        // 把ScrollService和UserService注入到View里，不然View用不了
        this.consoleView.setScrollService(scrollService);
        this.consoleView.setUserService(userService);  // Sprint 3: 用于更新用户资料
        
        // 创建测试账户 - 方便手动测试
        createTestAccounts();

        logger.info("MainController initialized successfully.");
    }
    
    // 创建测试账户和一些测试数据
    // 这样就不用每次都手动注册了，直接用testuser1登录就行
    private void createTestAccounts() {
        try {
            // 测试账户1 - 有2个scrolls
            User user1;
            if (!userService.existsByUsername("testuser1")) {
                user1 = userService.register(
                    "testuser1", 
                    "Password123!",  // 密码符合要求：首字母大写+末尾特殊符号
                    "testuser1@vsas.com", 
                    "0412345678", 
                    "Test User One", 
                    "test-user-1"
                );
            } else {
                user1 = userService.findByUsername("testuser1").orElseThrow();
                logger.info("Test user1 already exists, skipping registration");
            }
            
            // 测试账户2 - 有1个scroll，用来测试用户隔离
            User user2;
            if (!userService.existsByUsername("testuser2")) {
                user2 = userService.register(
                    "testuser2", 
                    "Securepass456!",  // 符合要求：首字母大写+末尾特殊符号
                    "testuser2@vsas.com", 
                    "0498765432", 
                    "Test User Two", 
                    "test-user-2"
                );
            } else {
                user2 = userService.findByUsername("testuser2").orElseThrow();
                logger.info("Test user2 already exists, skipping registration");
            }
            
            // 给user1创建一些scrolls，方便测试编辑和删除功能
            createTestScrollsWithData(user1, user2);
            
            // 为 testuser1 设置一个测试头像（如果测试头像文件存在）
            // 这样可以直接测试 View Avatar 功能
            try {
                java.nio.file.Path testAvatarPath = java.nio.file.Paths.get("data/test-avatar.png");
                if (java.nio.file.Files.exists(testAvatarPath)) {
                    userService.uploadAvatar(user1.getUserId(), testAvatarPath.toString());
                    logger.info("Test avatar set for testuser1");
                }
            } catch (Exception e) {
                logger.debug("Could not set test avatar for testuser1: {}", e.getMessage());
                // 静默失败，不影响其他功能
            }
            
            // 创建一个Admin测试账户
            User admin;
            if (!userService.existsByUsername("admin")) {
                admin = userService.createAdminUser(
                    "admin",
                    "Admin123!",
                    "admin@vsas.com",
                    "0400000000",
                    "System Administrator",
                    "admin-001"
                );
            } else {
                admin = userService.findByUsername("admin").orElseThrow();
                logger.info("Admin account already exists, skipping creation");
            }

            logger.info("Test accounts and scrolls created successfully");
            // 在控制台显示测试账户信息，方便测试的时候直接看到
            System.out.println("\n[SYSTEM] Test accounts created:");
            System.out.println("  Username: testuser1 | Password: Password123!");
            System.out.println("  Username: testuser2 | Password: SecurePass456#");
            System.out.println("  Admin   : admin     | Password: Admin123!   ");
        } catch (Exception e) {
            logger.error("Failed to create test accounts: {}", e.getMessage());
        }
    }
    
    // 创建测试用的scrolls，包含实际的文件数据
    private void createTestScrollsWithData(User user1, User user2) {
        try {
            // 为 testuser1 创建 3 个 scrolls
            Scroll scroll1 = scrollService.uploadScroll(
                "Ancient Wisdom Scroll", 
                user1.getUserId(), 
                "data/test-scroll1.txt", 
                1024
            );
            // 模拟一些下载次数 - scroll1已经在repository中，直接设置下载次数
            scroll1.setDownloadCount(5);
            
            Scroll scroll2 = scrollService.uploadScroll(
                "Secret Techniques Manual", 
                user1.getUserId(), 
                "data/test-scroll2.txt", 
                2048
            );
            scroll2.setDownloadCount(12);
            
            Scroll scroll3 = scrollService.uploadScroll(
                "Mystical Incantations", 
                user1.getUserId(), 
                "data/test-scroll3.txt", 
                3072
            );
            scroll3.setDownloadCount(8);
            
            // 为 testuser2 创建 2 个 scrolls
            Scroll scroll4 = scrollService.uploadScroll(
                "Dragon Scroll of Fire", 
                user2.getUserId(), 
                "data/test-scroll4.txt", 
                1536
            );
            scroll4.setDownloadCount(20);
            
            Scroll scroll5 = scrollService.uploadScroll(
                "Elven Poetry Collection", 
                user2.getUserId(), 
                "data/test-scroll5.txt", 
                4096
            );
            scroll5.setDownloadCount(3);
            
            logger.info("Created {} test scrolls with sample data", 5);
        } catch (Exception e) {
            logger.warn("Could not create test scrolls: {}", e.getMessage());
        }
    }

    public void start() {
        logger.info("MainController starting...");
        consoleView.showWelcomeMessage();

        boolean running = true;
        while (running) {
            // Check if user is logged in or in guest mode
            User currentUser = consoleView.getCurrentUser();
            if (currentUser != null) {
                // User is logged in or in guest mode, use ConsoleView's menu system
                consoleView.display();
                // If display() returns, user logged out or exited guest mode, reset state and continue with guest menu
                consoleView.setCurrentUser(null);
                consoleView.resetDisplay(); // Reset for next session
                continue;
            }
            
            // Show guest menu
            showMainMenu();
            System.out.print("Enter your choice: ");
            
            // Check if input is available
            if (!scanner.hasNextLine()) {
                System.out.println("No input available. Exiting...");
                break;
            }
            
            String choice = scanner.nextLine().trim();
            running = handleMenuChoice(choice);
        }

        System.out.println("Thank you for using VSAS. Goodbye!");
        logger.info("MainController stopped.");
    }

    private void showMainMenu() {
        System.out.println("\n=== VSAS Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. Exit");
        System.out.println("=====================");
    }

    // Implement menu handling
    private boolean handleMenuChoice(String choice) {
        switch (choice) {
            case "1" -> handleLogin();
            case "2" -> handleRegister();
            case "3" -> handleGuest();
            case "4" -> {
                return false;
            }
            default -> System.out.println("Invalid choice. Please try again.");
        }
        return true;
    }

    // 处理登录 - 重要：登录成功后要set currentUser
    private void handleLogin() {
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        String password = InputUtils.readPassword(scanner, "Password: ");

        try {
            // 调用service验证用户名密码
            User user = userService.login(username, password);
            consoleView.setCurrentUser(user);  // 设置当前用户，这样后面才知道是谁登录的
            consoleView.showMessage("Login successful! Welcome, " + user.getFullName());
            
            // MainController.start() will detect logged-in user and call consoleView.display()
            // which will show admin menu if user is admin
        } catch (Exception e) {
            consoleView.showError("Login failed: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.println("\n=== Register ===");

        // username
        String username;
        while (true) {
            System.out.print("Username: ");
            username = scanner.nextLine().trim();
            if (!username.isEmpty()) break;
            consoleView.showError("Username cannot be empty.");
        }

        // password with anonymization
        String password;
        while (true) {
            password = InputUtils.readPassword(scanner, "Password: ");
            if (!password.isBlank()) break;
            consoleView.showError("Password cannot be empty.");
        }

        // email
        String email;
        while (true) {
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            if (ValidationUtils.isValidEmail(email)) break;
            consoleView.showError("Invalid email. Example: name@example.com");
        }

        // phone
        String phone;
        while (true) {
            System.out.print("Phone: ");
            phone = scanner.nextLine().trim();
            if (ValidationUtils.isValidPhone(phone)) break;
            consoleView.showError("Invalid phone.");
        }

        // full name
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();

        try {
            User newUser = userService.register(username, password, email, phone, fullName, UUID.randomUUID().toString());
            consoleView.setCurrentUser(newUser);
            consoleView.showMessage("Registered successfully! Welcome, " + (newUser.getFullName() == null ? newUser.getUsername() : newUser.getFullName()));
            
            consoleView.display();
        } catch (Exception e) {
            consoleView.showError("Registration failed: " + e.getMessage());
        }
    }


    private void handleGuest() {
        System.out.println("\n=== Browse as Guest ===");
        User guest = new User();  // 创建一个临时的guest用户
        guest.setUserType(User.UserType.GUEST);
        guest.setFullName("Guest User");
        consoleView.setCurrentUser(guest);
        consoleView.showMessage("You are now browsing as Guest. Access is restricted - read-only mode.");
        // MainController.start() will detect guest user and call consoleView.display()
        // which will show the Guest Mode Menu
    }

}
