package com.vsas.controller;

import com.vsas.model.Scroll;
import com.vsas.model.User;
import com.vsas.repository.InMemoryScrollRepository;
import com.vsas.repository.InMemoryUserRepository;
import com.vsas.repository.ScrollRepository;
import com.vsas.repository.UserRepository;
import com.vsas.service.ScrollService;
import com.vsas.service.UserService;
import com.vsas.view.ConsoleView;
import com.vsas.view.MainView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;
import java.util.UUID;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private ConsoleView consoleView;
    private UserService userService;
    private ScrollService scrollService;
    private final Scanner scanner = new Scanner(System.in);  // 用于读取用户输入

    // 构造函数 - 初始化所有东西
    public MainController() {
        this.consoleView = new ConsoleView();

        // 初始化UserService - 用内存存储（不用数据库）
        UserRepository userRepo = new InMemoryUserRepository();
        this.userService = new UserService(userRepo);
        
        // 初始化ScrollService - Sprint 2新加的
        ScrollRepository scrollRepo = new InMemoryScrollRepository();
        this.scrollService = new ScrollService(scrollRepo);
        
        // 把ScrollService注入到View里，不然View用不了
        this.consoleView.setScrollService(scrollService);
        
        // 创建测试账户 - 方便手动测试
        createTestAccounts();

        logger.info("MainController initialized successfully.");
    }
    
    // 创建测试账户和一些测试数据
    // 这样就不用每次都手动注册了，直接用testuser1登录就行
    private void createTestAccounts() {
        try {
            // 测试账户1 - 有2个scrolls
            User user1 = userService.register(
                "testuser1", 
                "Password123!",  // 密码符合要求：大写+小写+数字+特殊符号
                "testuser1@vsas.com", 
                "0412345678", 
                "Test User One", 
                "test-user-1"
            );
            
            // 测试账户2 - 有1个scroll，用来测试用户隔离
            User user2 = userService.register(
                "testuser2", 
                "SecurePass456#",  // 另一个符合要求的密码
                "testuser2@vsas.com", 
                "0498765432", 
                "Test User Two", 
                "test-user-2"
            );
            
            // 给user1创建一些scrolls，方便测试编辑和删除功能
            scrollService.uploadScroll("Ancient Wisdom Scroll", "test-user-1", "/path/scroll1.dat", 2048);
            scrollService.uploadScroll("Secret Techniques Manual", "test-user-1", "/path/scroll2.dat", 4096);
            
            // 给user2也创建一个scroll
            scrollService.uploadScroll("Dragon Scroll", "test-user-2", "/path/scroll3.dat", 1024);
            
            logger.info("Test accounts and scrolls created successfully");
            // 在控制台显示测试账户信息，方便测试的时候直接看到
            System.out.println("\n[SYSTEM] Test accounts created:");
            System.out.println("  Username: testuser1 | Password: Password123!");
            System.out.println("  Username: testuser2 | Password: SecurePass456#");
        } catch (Exception e) {
            logger.error("Failed to create test accounts: {}", e.getMessage());
        }
    }

    public void start() {
        logger.info("MainController starting...");
        System.out.println("Welcome to Virtual Scroll Access System (VSAS)");

        boolean running = true;
        while (running) {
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
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            // 调用service验证用户名密码
            User user = userService.login(username, password);
            consoleView.setCurrentUser(user);  // 设置当前用户，这样后面才知道是谁登录的
            consoleView.showMessage("Login successful! Welcome, " + user.getFullName());
            
            // 进入主应用界面（ConsoleView的display方法）
            consoleView.display();
        } catch (Exception e) {
            consoleView.showError("Login failed: " + e.getMessage());
        }
    }

    // 处理注册 - 让新用户注册账号
    private void handleRegister() {
        System.out.println("\n=== Register ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();

        try {
            // 调用service注册新用户，自动生成UUID
            User newUser = userService.register(username, password, email, phone, fullName, UUID.randomUUID().toString());
            consoleView.setCurrentUser(newUser);  // 注册成功后直接登录
            consoleView.showMessage("Registered successfully! Welcome, " + newUser.getFullName());
            
            // 进入主应用界面
            consoleView.display();
        } catch (Exception e) {
            // 可能是密码太弱，或者用户名重复
            consoleView.showError("Registration failed: " + e.getMessage());
        }
    }

    // 访客模式 - 可以看但不能操作
    private void handleGuest() {
        System.out.println("\n=== Browse as Guest ===");
        User guest = new User();  // 创建一个临时的guest用户
        guest.setFullName("Guest User");
        consoleView.setCurrentUser(guest);
        consoleView.showMessage("You are now browsing as Guest. Limited access mode.");
        // 进入主应用界面（但权限受限）
        try {
            consoleView.display();
        } catch (Exception e) {
            // 如果有异常（比如测试环境），记录一下
            logger.warn("Display loop ended: {}", e.getMessage());
        }
    }
}
