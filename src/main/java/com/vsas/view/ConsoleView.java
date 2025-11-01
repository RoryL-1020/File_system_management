package com.vsas.view;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import com.vsas.model.Scroll;
import com.vsas.model.User;
import com.vsas.service.ScrollService;
import com.vsas.service.UserService;
import com.vsas.utils.InputUtils;
import com.vsas.utils.ValidationUtils;

// ConsoleView - 控制台UI实现类
// 负责所有的用户交互界面，包括菜单、输入、显示等
public class ConsoleView implements MainView {
    private Scanner scanner;
    private User currentUser;  // 当前登录的用户，null表示未登录
    private boolean running;   // 控制主循环是否继续
    private ScrollService scrollService;  // Sprint 2新加的，用于scroll操作
    private UserService userService;  // Sprint 3新加的，用于用户资料更新
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    // 设置ScrollService - 从MainController注入进来的
    public void setScrollService(ScrollService scrollService) {
        this.scrollService = scrollService;
    }

    // 设置UserService - 从MainController注入进来的
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void display() {
        // Don't show welcome message here, it's already shown by MainController
        resetDisplay(); // Reset running flag when starting display
        while (running) {
            if (currentUser == null) {
                // User logged out, exit display loop to return to MainController
                stopDisplay();
                break;
            } else if (currentUser.isGuest()) {
                // User is in guest mode, show guest-only menu
                showGuestModeMenu();
            } else {
                showMainMenu();
            }
        }
    }

    public void showWelcomeMessage() {
        System.out.println("================================================");
        System.out.println("    Virtual Scroll Access System (VSAS)");
        System.out.println("         Welcome to the Library of Agility");
        System.out.println("================================================\n");
    }

    @Override
    public void showLoginView() {
        System.out.println("\n=== Login ===");
        System.out.println("(Login functionality to be implemented by Developer)");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    @Override
    public void showRegistrationView() {
        System.out.println("\n=== Register ===");
        System.out.println("Password requirements:");
        System.out.println("- At least 8 characters");
        System.out.println("- Must start with uppercase letter (A-Z)");
        System.out.println("- Must contain lowercase letters (a-z)");
        System.out.println("- Must contain at least one digit (0-9)");
        System.out.println("- Must end with special character (!@#$%^&*)");
        System.out.println();

        // username
        String username;
        while (true) {
            System.out.print("Username: ");
            username = scanner.nextLine().trim();
            if (!username.isEmpty()) break;
            showError("Username cannot be empty.");
        }

        // password
        String password;
        while (true) {
            password = InputUtils.readPassword(scanner, "Password: ");
            if (!password.isBlank()) break;
            showError("Password cannot be empty.");
        }

        // email
        String email;
        while (true) {
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            if (ValidationUtils.isValidEmail(email)) break;
            showError("Invalid email. Example: name@example.com");
        }

        // phone
        String phone;
        while (true) {
            System.out.print("Phone: ");
            phone = scanner.nextLine().trim();
            if (ValidationUtils.isValidPhone(phone)) break;
            showError("Invalid phone.");
        }

        // full name
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();

        try {
            User newUser = userService.register(
                    username, password, email, phone, fullName,
                    java.util.UUID.randomUUID().toString()
            );
            setCurrentUser(newUser);
            showMessage("Registered successfully! Welcome, " +
                    (newUser.getFullName() == null ? newUser.getUsername() : newUser.getFullName()));

        } catch (Exception e) {
            showError("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public void showMainMenu() {
        if (currentUser == null) {
            return; // User logged out, let display() loop handle guest menu
        }
        
        if (currentUser.isAdmin()) {
            showAdminMenu();
            return;
        }

        System.out.println("\n=== Main Menu ===");
        System.out.println("User: " + currentUser.getFullName() + " [" + currentUser.getUserType() + "]");
        System.out.println("1. View Scrolls");
        System.out.println("2. Upload Scroll");
        System.out.println("3. My Scrolls");
        System.out.println("4. My Profile");
        System.out.println("5. Logout");
        System.out.println("6. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine();
        handleMainMenuChoice(choice);
    }

    private void showGuestMenu() {
        System.out.println("\n=== VSAS Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine();
        handleGuestMenuChoice(choice);
    }
    
    /**
     * Show Guest Mode Menu - read-only mode with limited access
     */
    private void showGuestModeMenu() {
        System.out.println("\n=== Guest Menu ===");
        System.out.println("Access Restricted - Read-Only Mode");
        System.out.println("1. Guest View Scrolls");
        System.out.println("2. Preview Scrolls");
        System.out.println("3. Exit Guest Mode");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        handleGuestModeMenuChoice(choice);
    }

    private void handleGuestMenuChoice(String choice) {
        switch (choice) {
            case "1":
                // Use interactive login for runtime; keep showLoginView() as placeholder for tests
                guestLoginInteractive();
                break;
            case "2":
                showRegistrationView();
                break;
            case "3":
                browseAsGuest();
                break;
            case "4":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }
    
    /**
     * Handle Guest Mode Menu choices
     */
    private void handleGuestModeMenuChoice(String choice) {
        switch (choice) {
            case "1":
                viewScrollsAsGuest();
                break;
            case "2":
                previewScrollsAsGuest();
                break;
            case "3":
                // Exit guest mode
                currentUser = null;
                showMessage("Exited guest mode.");
                stopDisplay(); // Exit display loop to return to MainController
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    // Interactive login flow used from Guest menu
    private void guestLoginInteractive() {
        if (userService == null) {
            showError("User service not available.");
            return;
        }
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        String password = InputUtils.readPassword(scanner, "Password: ");
        try {
            User user = userService.login(username, password);
            setCurrentUser(user);
            showMessage("Login successful! Welcome, " + user.getFullName());
        } catch (Exception e) {
            showError("Login failed: " + e.getMessage());
        }
    }

    private void handleMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                viewScrolls();
                break;
            case "2":
                uploadScroll();
                break;
            case "3":
                myScrolls();
                break;
            case "4":
                myProfile();
                break;
            case "5":
                logout();
                return; // Return immediately after logout to let display() loop show guest menu
            case "6":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    // ==================== Admin Menu ====================
    private void showAdminMenu() {
        if (currentUser == null || !currentUser.isAdmin()) {
            return; // User logged out or no longer admin, let display() loop handle guest menu
        }
        
        System.out.println("\n=== Admin Menu ===");
        System.out.println("Admin: " + currentUser.getFullName() + " [" + currentUser.getUserType() + "]");
        System.out.println("1. View All Users");
        System.out.println("2. Add User");
        System.out.println("3. Delete User");
        System.out.println("4. Create Admin Account");
        System.out.println("5. Promote User to Admin");
        System.out.println("6. View Scroll Statistics");
        System.out.println("7. View Scrolls");
        System.out.println("8. My Profile");
        System.out.println("9. Logout");
        System.out.println("10. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                viewAllUsers();
                break;
            case "2":
                addUserByAdmin();
                break;
            case "3":
                deleteUserByAdmin();
                break;
            case "4":
                createAdminAccount();
                break;
            case "5":
                promoteUserToAdmin();
                break;
            case "6":
                viewScrollStatistics();
                break;
            case "7":
                viewScrolls();
                break;
            case "8":
                myProfile();
                break;
            case "9":
                logout();
                return; // Return immediately after logout to let display() loop show guest menu
            case "10":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    private void viewAllUsers() {
        if (userService == null || currentUser == null) {
            showError("User service not available.");
            return;
        }
        try {
            List<User> users = userService.getAllUsersForAdmin(currentUser.getUserId());
            if (users.isEmpty()) {
                System.out.println("No users found.");
                System.out.print("\nPress Enter to return...");
                scanner.nextLine();
                return;
            }
            System.out.printf("%-20s %-20s %-25s %-15s %-10s %-20s%n",
                    "Username", "Full Name", "Email", "Phone", "Type", "Created At");
            System.out.println("-----------------------------------------------------------------------------------------------------------");
            for (User u : users) {
                System.out.printf("%-20s %-20s %-25s %-15s %-10s %-20s%n",
                        nz(u.getUsername()), nz(u.getFullName()), nz(u.getEmail()), nz(u.getPhoneNumber()),
                        u.getUserType(), u.getCreatedAt() == null ? "N/A" : u.getCreatedAt().format(DATE_FORMATTER));
            }
            System.out.println("-----------------------------------------------------------------------------------------------------------");
            System.out.print("\nPress Enter to return...");
            scanner.nextLine();
        } catch (Exception e) {
            showError("Failed to fetch users: " + e.getMessage());
        }
    }

    private void addUserByAdmin() {
        if (userService == null || currentUser == null) {
            showError("User service not available.");
            return;
        }
        System.out.println("\n=== Add User (Admin) ===");
        System.out.println("Password requirements:");
        System.out.println("- At least 8 characters");
        System.out.println("- Must start with uppercase letter (A-Z)");
        System.out.println("- Must contain lowercase letters (a-z)");
        System.out.println("- Must contain at least one digit (0-9)");
        System.out.println("- Must end with special character (!@#$%^&*)");
        System.out.println();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        String password = InputUtils.readPassword(scanner, "Password: ");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!ValidationUtils.isValidEmail(email)) {
            showError("Invalid email format.");
            return;
        }
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        if (!ValidationUtils.isValidPhone(phone)) {
            showError("Invalid phone format.");
            return;
        }
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();

        try {
            userService.createUserByAdmin(username, password, email, phone, fullName, java.util.UUID.randomUUID().toString(), currentUser.getUserId());
            showMessage("User created successfully.");
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Password is too weak") || e.getMessage().contains("too weak")) {
                showError("Failed to create user: Password is too weak.");
                System.out.println("Please ensure the password meets all requirements listed above.");
            } else {
                showError("Failed to create user: " + e.getMessage());
            }
        } catch (Exception e) {
            showError("Failed to create user: " + e.getMessage());
        }
    }

    private void deleteUserByAdmin() {
        if (userService == null || currentUser == null) {
            showError("User service not available.");
            return;
        }
        System.out.println("\n=== Delete User (Admin) ===");
        System.out.print("Enter target userId (or username): ");
        String input = scanner.nextLine().trim();

        try {
            // If input is not a known userId, try resolve by username
            java.util.Optional<User> byId = userService.getAllUsersForAdmin(currentUser.getUserId()).stream()
                    .filter(u -> input.equals(u.getUserId()) || input.equals(u.getUsername()))
                    .findFirst();
            if (byId.isEmpty()) {
                showError("User not found.");
                return;
            }
            String targetUserId = byId.get().getUserId();

            if (currentUser.getUserId().equals(targetUserId)) {
                showError("Admin cannot delete themselves.");
                return;
            }
            System.out.print("Are you sure? Type 'YES' to confirm: ");
            String confirm = scanner.nextLine().trim();
            if (!"YES".equals(confirm)) {
                showMessage("Deletion cancelled.");
                return;
            }
            userService.deleteUser(targetUserId, currentUser.getUserId());
            showMessage("User deleted.");
        } catch (Exception e) {
            showError("Failed to delete user: " + e.getMessage());
        }
    }

    private void promoteUserToAdmin() {
        if (userService == null || currentUser == null) {
            showError("User service not available.");
            return;
        }
        System.out.println("\n=== Promote User to Admin ===");
        System.out.print("Enter target userId (or username): ");
        String input = scanner.nextLine().trim();
        
        try {
            // Try to resolve by username if input is not a known userId
            java.util.Optional<User> byId = userService.getAllUsersForAdmin(currentUser.getUserId()).stream()
                    .filter(u -> input.equals(u.getUserId()) || input.equals(u.getUsername()))
                    .findFirst();
            if (byId.isEmpty()) {
                showError("User not found.");
                return;
            }
            String targetUserId = byId.get().getUserId();
            
            if (byId.get().isAdmin()) {
                showError("User is already an admin.");
                return;
            }
            
            System.out.print("Are you sure you want to promote this user to admin? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            if (!"yes".equalsIgnoreCase(confirm)) {
                showMessage("Promotion cancelled.");
                return;
            }
            
            userService.promoteToAdmin(targetUserId, currentUser.getUserId());
            showMessage("User promoted to admin successfully.");
        } catch (Exception e) {
            showError("Failed to promote user: " + e.getMessage());
        }
    }
    
    private void createAdminAccount() {
        if (userService == null || currentUser == null) {
            showError("User service not available.");
            return;
        }
        System.out.println("\n=== Create Admin Account ===");
        System.out.println("Password requirements:");
        System.out.println("- At least 8 characters");
        System.out.println("- Must start with uppercase letter (A-Z)");
        System.out.println("- Must contain lowercase letters (a-z)");
        System.out.println("- Must contain at least one digit (0-9)");
        System.out.println("- Must end with special character (!@#$%^&*)");
        System.out.println();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        String password = InputUtils.readPassword(scanner, "Password: ");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!ValidationUtils.isValidEmail(email)) {
            showError("Invalid email format.");
            return;
        }
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        if (!ValidationUtils.isValidPhone(phone)) {
            showError("Invalid phone format.");
            return;
        }
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();

        try {
            userService.createAdminUser(username, password, email, phone, fullName, java.util.UUID.randomUUID().toString(), currentUser.getUserId());
            showMessage("Admin user created successfully.");
            System.out.println("New admin account: " + username);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Password is too weak") || e.getMessage().contains("too weak")) {
                showError("Failed to create admin user: Password is too weak.");
                System.out.println("Please ensure the password meets all requirements listed above.");
            } else if (e.getMessage().contains("already exists")) {
                showError("Failed to create admin user: " + e.getMessage());
                System.out.println("Username or User ID already exists. Please choose a different username.");
            } else {
                showError("Failed to create admin user: " + e.getMessage());
            }
        } catch (IllegalStateException e) {
            showError("Failed to create admin user: " + e.getMessage());
        } catch (Exception e) {
            showError("Failed to create admin user: " + e.getMessage());
        }
    }

    private void viewScrollStatistics() {
        if (scrollService == null) {
            showError("Scroll service not available.");
            return;
        }
        System.out.println("\n=== Scroll Statistics ===");
        try {
            List<java.util.Map<String, Object>> stats = scrollService.getAllScrollStats();
            if (stats.isEmpty()) {
                System.out.println("No scrolls available.");
                System.out.print("\nPress Enter to return...");
                scanner.nextLine();
                return;
            }
            System.out.printf("%-20s %-22s %-12s %-10s %-10s %-19s%n",
                    "Scroll ID", "Scroll Name", "Uploader", "Uploads", "Downloads", "Upload Date");
            System.out.println("------------------------------------------------------------------------------------------------");
            for (java.util.Map<String, Object> m : stats) {
                String id = String.valueOf(m.get("scrollId"));
                String name = String.valueOf(m.get("scrollName"));
                String uploader = String.valueOf(m.get("uploaderId"));
                long uploads = ((Number) m.get("uploadCount")).longValue();
                long downloads = ((Number) m.get("downloadCount")).longValue();
                Object uploadDate = m.get("uploadDate");
                String dateStr = uploadDate instanceof java.time.LocalDateTime ? ((java.time.LocalDateTime) uploadDate).format(DATE_FORMATTER) : "N/A";
                System.out.printf("%-20s %-22s %-12s %-10d %-10d %-19s%n",
                        truncate(nz(id), 18), truncate(nz(name), 20), truncate(nz(uploader), 10), uploads, downloads, dateStr);
            }
            System.out.println("------------------------------------------------------------------------------------------------");
            System.out.print("\nPress Enter to return...");
            scanner.nextLine();
        } catch (Exception e) {
            showError("Failed to load statistics: " + e.getMessage());
        }
    }

    private void browseAsGuest() {
        currentUser = new User();
        currentUser.setUserType(User.UserType.GUEST);
        currentUser.setFullName("Guest User");
        showMessage("You are now browsing as a guest. Access is restricted - read-only mode.");
        // After setting guest user, MainController will detect it and call display()
        // which will show the Guest Mode Menu
    }
    
    /**
     * Preview scrolls as guest (direct preview without viewing list)
     */
    private void previewScrollsAsGuest() {
        if (scrollService == null) {
            showError("Scroll service not available.");
            return;
        }
        
        List<Scroll> scrolls = scrollService.getAllScrolls();
        
        if (scrolls.isEmpty()) {
            System.out.println("No scrolls available to preview.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }
        
        System.out.println("\n=== Preview Scrolls (Guest Mode) ===");
        System.out.println("Available scrolls:");
        for (int i = 0; i < scrolls.size(); i++) {
            Scroll s = scrolls.get(i);
            System.out.println((i + 1) + ". " + s.getScrollName() + " (ID: " + s.getScrollId() + ")");
        }
        
        System.out.print("\nEnter scroll number to preview (or 0 to return): ");
        String input = scanner.nextLine().trim();
        
        try {
            int choice = Integer.parseInt(input);
            if (choice == 0) {
                return;
            }
            if (choice > 0 && choice <= scrolls.size()) {
                previewFromList(scrolls, true);
            } else {
                showError("Invalid scroll number.");
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
        }
    }

    // ========== Guest: View Scrolls ==========
    private void viewScrollsAsGuest() {
        System.out.println("\n=== View Scrolls (Guest Mode) ===");

        if (scrollService == null) {
            showError("Scroll service not available.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        List<Scroll> scrolls = scrollService.getAllScrolls();

        if (scrolls.isEmpty()) {
            System.out.println("No scrolls available. Please check back later.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        printScrollTableHeader();
        int i = 1;
        for (Scroll s : scrolls) {
            System.out.printf("%-3d %-20s %-25s %-10s %-11d %-11d %-19s %-12s%n",
                    i++,
                    truncate(nz(s.getScrollId()), 18),
                    truncate(nz(s.getScrollName()), 23),
                    humanSize(s.getFileSize()),
                    s.getDownloadCount(),
                    s.getUploadCount(),
                    s.getUploadDate() != null ? s.getUploadDate().format(DATE_FORMATTER) : "N/A",
                    truncate(nz(s.getUploaderId()), 10));
        }
        printScrollTableFooter();

        System.out.println("\n[INFO] As a guest, you can only preview scrolls (no download)");
        System.out.println("\nOptions:");
        System.out.println("1. Preview a scroll");
        System.out.println("2. Return to menu");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        if ("1".equals(choice)) {
            previewFromList(scrolls, true);
        }
    }

    // ========== Logged-in: View Scrolls ==========
    private void viewScrolls() {
        System.out.println("\n=== View Scrolls ===");

        if (scrollService == null) {
            showError("Scroll service not available.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        // 登录/访客检查
        if (currentUser == null) {
            showError("Please login first.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        List<Scroll> scrolls = scrollService.getAllScrolls();
        if (scrolls.isEmpty()) {
            System.out.println("No scrolls available yet.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        printScrollTableHeader();
        int i = 1;
        for (Scroll s : scrolls) {
            boolean mine = currentUser.getUserId() != null
                    && currentUser.getUserId().equals(s.getUploaderId());
            String name = truncate(nz(s.getScrollName()), 20) + (mine ? " (mine)" : "");
            System.out.printf("%-3d %-20s %-25s %-10s %-11d %-11d %-19s %-12s%n",
                    i++,
                    truncate(nz(s.getScrollId()), 18),
                    name,
                    humanSize(s.getFileSize()),
                    s.getDownloadCount(),
                    s.getUploadCount(),
                    s.getUploadDate() != null ? s.getUploadDate().format(DATE_FORMATTER) : "N/A",
                    truncate(nz(s.getUploaderId()), 10));
        }
        printScrollTableFooter();

        // 显示统计摘要
        System.out.printf("\nTotal Scrolls: %d | Your Scrolls: %d%n",
                scrolls.size(),
                (int) scrolls.stream().filter(s -> currentUser.getUserId() != null
                        && currentUser.getUserId().equals(s.getUploaderId())).count());

        // 交互选项菜单
        System.out.println("\nOptions:");
        System.out.println("1. Preview a scroll");
        System.out.println("2. Download a scroll");
        System.out.println("3. Search/Filter scrolls");
        System.out.println("4. Return to menu");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                previewScrollFromList(scrolls);
                break;
            case "2":
                downloadScrollFromList(scrolls);
                break;
            case "3":
                searchScrollsUI();
                break;
            case "4":
                return;
            default:
                showError("Invalid option");
        }
    }

    // ========== Upload Scroll ==========
    private void uploadScroll() {
        System.out.println("\n=== Upload Scroll ===");

        if (scrollService == null) {
            showError("Scroll service not available.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        // 必须登录（不是访客）
        if (currentUser == null || currentUser.getUserId() == null) {
            showError("You must be logged in to upload a scroll.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        // 输入名称（必填）
        System.out.print("Enter scroll name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            showError("Scroll name cannot be empty.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        // 输入“文件路径”（这里先作为元数据占位，不做真实IO）
        System.out.print("Enter file path (metadata only for now): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = "/virtual/storage/" + name.replaceAll("\\s+", "_");
        }

        // 输入文件大小（数字，>=0）
        Long size = readNonNegativeLong("Enter file size in bytes (e.g. 2048): ");
        if (size == null) {
            showError("Invalid file size.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        try {
            scrollService.uploadScroll(name, currentUser.getUserId(), path, size);
            showMessage("Upload successful!");
        } catch (IllegalArgumentException ex) {
            showError("Upload failed: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Upload failed: " + ex.getMessage());
        }

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    // ========== Helpers ==========
    private void printScrollTableHeader() {
        System.out.printf("%-3s %-20s %-25s %-10s %-11s %-11s %-19s %-12s%n",
                "#", "Scroll ID", "Scroll Name", "Size", "Downloads", "Uploads", "Upload Date", "Uploader");
        System.out.println("---------------------------------------------------------------------------------------------------------------------");
    }

    private void printScrollTableFooter() {
        System.out.println("---------------------------------------------------------------------------------------------------------------------");
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 1)) + "…";
    }

    private String nz(String s) {
        return (s == null || s.isEmpty()) ? "N/A" : s;
    }

    private String humanSize(long bytes) {
        if (bytes < 0) return "N/A";
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format("%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format("%.1f MB", mb);
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    private Long readNonNegativeLong(String prompt) {
        System.out.print(prompt);
        String in = scanner.nextLine().trim();
        try {
            long v = Long.parseLong(in);
            if (v < 0) return null;
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // "My Scrolls" 页面 - 显示当前用户上传的所有scrolls
    // 这里可以进行编辑和删除操作
    private void myScrolls() {
        // 先检查scrollService是否初始化了
        if (scrollService == null) {
            showError("Scroll service not available");
            return;
        }

        // 检查用户是否登录
        if (currentUser == null || currentUser.getUserId() == null) {
            showError("You must be logged in to view your scrolls");
            return;
        }

        System.out.println("\n=== My Scrolls ===");
        // 获取当前用户的所有scrolls
        List<Scroll> myScrolls = scrollService.getScrollsByUploader(currentUser.getUserId());

        // 如果用户还没上传过scroll
        if (myScrolls.isEmpty()) {
            System.out.println("You haven't uploaded any scrolls yet.");
            System.out.println("\nPress Enter to return...");
            scanner.nextLine();
            return;
        }

        // 显示用户的scrolls，用循环遍历
        System.out.println("\nYour Scrolls:");
        for (int i = 0; i < myScrolls.size(); i++) {
            Scroll scroll = myScrolls.get(i);
            System.out.printf("%d. %s%n", i + 1, scroll.getScrollName());  // 编号从1开始
            System.out.printf("   ID: %s%n", scroll.getScrollId());
            System.out.printf("   Uploaded: %s%n", scroll.getUploadDate().format(DATE_FORMATTER));
            System.out.printf("   Last Modified: %s%n", scroll.getLastModified().format(DATE_FORMATTER));
            System.out.printf("   Downloads: %d%n", scroll.getDownloadCount());
            System.out.println();
        }

        // 显示操作选项 - 可以编辑或删除
        System.out.println("\nOptions:");
        System.out.println("1. Edit a scroll");
        System.out.println("2. Delete a scroll");
        System.out.println("3. Return to main menu");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                editScrollFromList(myScrolls);  // 编辑功能
                break;
            case "2":
                deleteScrollFromList(myScrolls);  // 删除功能
                break;
            case "3":
                return;  // 返回主菜单
            default:
                showError("Invalid option");
        }
    }

    // ========== 编辑scroll功能 - Kaffa实现的 ==========
    // 从列表选择要编辑的scroll
    private void editScrollFromList(List<Scroll> scrolls) {
        System.out.print("\nEnter scroll number to edit (or 0 to cancel): ");
        String input = scanner.nextLine().trim();

        try {
            int choice = Integer.parseInt(input);
            if (choice == 0) {
                return;  // 用户取消了
            }
            // 检查编号是否有效
            if (choice < 1 || choice > scrolls.size()) {
                showError("Invalid scroll number");
                return;
            }

            // 从列表中获取对应的scroll（注意：列表是从1开始，数组是从0开始）
            Scroll scroll = scrolls.get(choice - 1);
            editScroll(scroll);
        } catch (NumberFormatException e) {
            showError("Please enter a valid number");  // 输入的不是数字
        }
    }

    // 实际执行编辑操作
    private void editScroll(Scroll scroll) {
        System.out.println("\n=== Edit Scroll ===");
        System.out.printf("Current name: %s%n", scroll.getScrollName());
        System.out.print("Enter new name (or press Enter to keep current): ");
        String newName = scanner.nextLine().trim();

        // 如果用户直接按Enter，就不修改
        if (newName.isEmpty()) {
            showMessage("Edit cancelled - no changes made");
            return;
        }

        // 调用service层更新scroll
        try {
            scrollService.updateScroll(scroll.getScrollId(), newName, currentUser.getUserId());
            showMessage("Scroll updated successfully!");
        } catch (IllegalStateException e) {
            showError(e.getMessage());  // 权限错误
        } catch (IllegalArgumentException e) {
            showError("Invalid input: " + e.getMessage());  // 输入验证错误
        } catch (Exception e) {
            showError("Failed to update scroll: " + e.getMessage());  // 其他错误
        }
    }

    // ========== 删除scroll功能 - Kaffa实现的 ==========
    // 从列表选择要删除的scroll
    private void deleteScrollFromList(List<Scroll> scrolls) {
        System.out.print("\nEnter scroll number to delete (or 0 to cancel): ");
        String input = scanner.nextLine().trim();

        try {
            int choice = Integer.parseInt(input);
            if (choice == 0) {
                return;  // 用户取消了
            }
            // 验证编号
            if (choice < 1 || choice > scrolls.size()) {
                showError("Invalid scroll number");
                return;
            }

            // 获取要删除的scroll
            Scroll scroll = scrolls.get(choice - 1);
            deleteScroll(scroll);
        } catch (NumberFormatException e) {
            showError("Please enter a valid number");
        }
    }

    // 执行删除操作 - 重要：要先确认！
    private void deleteScroll(Scroll scroll) {
        System.out.println("\n=== Delete Scroll ===");
        System.out.printf("Scroll: %s%n", scroll.getScrollName());
        System.out.printf("ID: %s%n", scroll.getScrollId());
        System.out.print("\nAre you sure you want to delete this scroll? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        // 只有输入yes才删除，其他输入都算取消
        if (!confirmation.equalsIgnoreCase("yes")) {
            showMessage("Deletion cancelled");
            return;
        }

        // 调用service删除
        try {
            scrollService.deleteScroll(scroll.getScrollId(), currentUser.getUserId());
            showMessage("Scroll deleted successfully!");
        } catch (IllegalStateException e) {
            showError(e.getMessage());  // 权限问题
        } catch (IllegalArgumentException e) {
            showError("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            showError("Failed to delete scroll: " + e.getMessage());
        }
    }

    // ==================== US-012: My Profile - Kaffa ====================
    private void myProfile() {
        System.out.println("\n=== My Profile ===");

        if (currentUser == null || currentUser.getUserId() == null) {
            showError("You must be logged in to view your profile.");
            System.out.println("Press Enter to return...");
            scanner.nextLine();
            return;
        }

        if (userService == null) {
            showError("User service not available.");
            System.out.println("Press Enter to return...");
            scanner.nextLine();
            return;
        }

        // 显示当前用户信息
        System.out.println("\nCurrent Information:");
        System.out.println("Full Name   : " + nz(currentUser.getFullName()));
        System.out.println("Username    : " + nz(currentUser.getUsername()));
        System.out.println("Email       : " + nz(currentUser.getEmail()));
        System.out.println("Phone       : " + nz(currentUser.getPhoneNumber()));
        System.out.println("User ID     : " + nz(currentUser.getUserId()));
        System.out.println("User Type   : " + nz(String.valueOf(currentUser.getUserType())));

        if (currentUser.hasAvatar()) {
            System.out.println("Avatar: Set");
            System.out.println("Avatar Updated: " + currentUser.getAvatarUpdatedAt().format(DATE_FORMATTER));
        } else {
            System.out.println("Avatar: Not set");
        }

        // 显示更新选项菜单
        System.out.println("\nUpdate Options:");
        System.out.println("1. Change Password");
        System.out.println("2. Change Email");
        System.out.println("3. Change Phone");
        System.out.println("4. Change Full Name");
        System.out.println("5. Upload Avatar");
        System.out.println("6. View Avatar");
        System.out.println("7. Delete Avatar");
        System.out.println("0. Return to Main Menu");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                updatePasswordUI();
                break;
            case "2":
                updateEmailUI();
                break;
            case "3":
                updatePhoneUI();
                break;
            case "4":
                updateFullNameUI();
                break;
            case "5":
                uploadAvatarUI();           // 新增!
                break;
            case "6":
                viewAvatarUI();             // 新增!
                break;
            case "7":
                deleteAvatarUI();           // 新增!
                break;
            case "0":
                return;
            default:
                showError("Invalid option");
        }
    }

    // ========== US-012: 修改密码界面 ==========
    private void updatePasswordUI() {
        System.out.println("\n=== Change Password ===");

        // 输入旧密码
        String oldPassword = InputUtils.readPassword(scanner, "Enter current password: ");
        if (oldPassword.isBlank()) {
            showError("Password cannot be empty");
            return;
        }

        // 输入新密码
        String newPassword = InputUtils.readPassword(scanner, "Enter new password: ");
        if (newPassword.isBlank()) {
            showError("Password cannot be empty");
            return;
        }

        // 确认新密码
        String confirmPassword = InputUtils.readPassword(scanner, "Confirm new password: ");
        if (!newPassword.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }

        // 调用service更新密码
        try {
            userService.updatePassword(currentUser.getUserId(), oldPassword, newPassword);
            showMessage("Password changed successfully!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Failed to change password: " + e.getMessage());
        }

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    // ========== US-012: 修改邮箱界面 ==========
    private void updateEmailUI() {
        System.out.println("\n=== Change Email ===");
        System.out.println("Current email: " + nz(currentUser.getEmail()));

        // 输入新邮箱
        System.out.print("Enter new email: ");
        String newEmail = scanner.nextLine().trim();

        if (newEmail.isEmpty()) {
            showError("Email cannot be empty");
            return;
        }

        // 验证邮箱格式
        if (!ValidationUtils.isValidEmail(newEmail)) {
            showError("Invalid email format. Example: name@example.com");
            return;
        }

        // 调用service更新邮箱
        try {
            User updated = userService.updateEmail(currentUser.getUserId(), newEmail);
            // 更新当前用户对象
            currentUser.setEmail(updated.getEmail());
            currentUser.setUpdatedAt(updated.getUpdatedAt());
            showMessage("Email changed successfully!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Failed to change email: " + e.getMessage());
        }

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    // ========== US-012: 修改电话界面 ==========
    private void updatePhoneUI() {
        System.out.println("\n=== Change Phone ===");
        System.out.println("Current phone: " + nz(currentUser.getPhoneNumber()));

        // 输入新电话
        System.out.print("Enter new phone: ");
        String newPhone = scanner.nextLine().trim();

        if (newPhone.isEmpty()) {
            showError("Phone cannot be empty");
            return;
        }

        // 验证电话格式
        if (!ValidationUtils.isValidPhone(newPhone)) {
            showError("Invalid phone format");
            return;
        }

        // 调用service更新电话
        try {
            User updated = userService.updatePhone(currentUser.getUserId(), newPhone);
            // 更新当前用户对象
            currentUser.setPhoneNumber(updated.getPhoneNumber());
            currentUser.setUpdatedAt(updated.getUpdatedAt());
            showMessage("Phone changed successfully!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Failed to change phone: " + e.getMessage());
        }

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    // ========== US-012: 修改姓名界面 ==========
    private void updateFullNameUI() {
        System.out.println("\n=== Change Full Name ===");
        System.out.println("Current name: " + nz(currentUser.getFullName()));

        // 输入新姓名
        System.out.print("Enter new full name: ");
        String newFullName = scanner.nextLine().trim();

        if (newFullName.isEmpty()) {
            showError("Full name cannot be empty");
            return;
        }

        // 调用service更新姓名
        try {
            User updated = userService.updateFullName(currentUser.getUserId(), newFullName);
            // 更新当前用户对象
            currentUser.setFullName(updated.getFullName());
            currentUser.setUpdatedAt(updated.getUpdatedAt());
            showMessage("Full name changed successfully!");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Failed to change full name: " + e.getMessage());
        }

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    private void logout() {
        currentUser = null;
        showMessage("You have been logged out successfully.");
        // Exit display() loop to return to MainController's guest menu
        // Note: running is not set to false, only currentUser is nulled
        // This allows display() to exit its loop when it checks currentUser
    }
    
    /**
     * Stop the display loop (used when user logs out)
     */
    public void stopDisplay() {
        this.running = false;
    }
    
    /**
     * Reset display loop state (used when starting a new display session)
     */
    public void resetDisplay() {
        this.running = true;
    }

    private void exitApplication() {
        showMessage("Thank you for using VSAS. Goodbye!");
        running = false;
    }

    // ========== 预览功能 - Guest用户专用 ==========
    private void previewFromList(List<Scroll> scrolls, boolean allowBack) {
        if (scrolls == null || scrolls.isEmpty()) {
            System.out.println("(no scrolls)");
            if (allowBack) { System.out.print("\nPress Enter to return..."); scanner.nextLine(); }
            return;
        }

        System.out.print("\nEnter scroll number to preview" + (allowBack ? " (or press Enter to go back)" : "") + ": ");
        String pick = scanner.nextLine().trim();
        if (allowBack && pick.isEmpty()) return;

        int idx;
        try {
            idx = Integer.parseInt(pick) - 1;
        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
            return;
        }
        if (idx < 0 || idx >= scrolls.size()) {
            showError("Invalid selection.");
            return;
        }

        Scroll chosen = scrolls.get(idx);
        displayScrollPreview(chosen);

        if (allowBack) {
            System.out.print("\nPress Enter to return...");
            scanner.nextLine();
        }
    }

    // ========== 预览功能 - 登录用户版本 ==========
    private void previewScrollFromList(List<Scroll> scrolls) {
        if (scrolls == null || scrolls.isEmpty()) {
            showError("No scrolls available.");
            return;
        }

        System.out.print("\nEnter scroll number to preview (or 0 to cancel): ");
        String input = scanner.nextLine().trim();

        if ("0".equals(input)) {
            return;
        }

        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx < 0 || idx >= scrolls.size()) {
                showError("Invalid scroll number.");
                return;
            }

            Scroll chosen = scrolls.get(idx);
            displayScrollPreview(chosen);

            System.out.print("\nPress Enter to return...");
            scanner.nextLine();
        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
        }
    }

    // ========== 显示Scroll预览 - 通用方法 ==========
    private void displayScrollPreview(Scroll scroll) {
        System.out.println("\n=== SCROLL PREVIEW ===");
        System.out.println("Scroll Name    : " + scroll.getScrollName());
        System.out.println("Scroll ID      : " + scroll.getScrollId());
        System.out.println("Uploader       : " + scroll.getUploaderId());
        System.out.println("File Size      : " + humanSize(scroll.getFileSize()));
        System.out.println("Upload Date    : " + scroll.getUploadDate().format(DATE_FORMATTER));
        System.out.println("Last Modified  : " + scroll.getLastModified().format(DATE_FORMATTER));
        System.out.println("Download Count : " + scroll.getDownloadCount());
        System.out.println("Upload Count   : " + scroll.getUploadCount());
        System.out.println("File Path      : " + scroll.getFilePath());

        // 显示文件内容预览（如果文件存在）
        try {
            Path filePath = Path.of(scroll.getFilePath());
            if (Files.exists(filePath)) {
                System.out.println("\nFile Content Preview (first 512 bytes):");
                byte[] content = Files.readAllBytes(filePath);
                int previewLength = Math.min(512, content.length);

                // 尝试以文本方式显示
                String preview = new String(content, 0, previewLength);
                if (preview.length() > 0) {
                    // 只显示前10行
                    String[] lines = preview.split("\n");
                    int linesToShow = Math.min(10, lines.length);
                    for (int i = 0; i < linesToShow; i++) {
                        System.out.println(lines[i]);
                    }
                    if (lines.length > 10) {
                        System.out.println("... (" + (lines.length - 10) + " more lines)");
                    }
                } else {
                    System.out.println("(Binary file - content not displayable as text)");
                }
            } else {
                System.out.println("\n[INFO] File not found on disk. Metadata only available.");
            }
        } catch (Exception e) {
            System.out.println("\n[WARN] Could not read file content: " + e.getMessage());
        }
    }

    // ========== 下载功能 - 为Leon预留 ==========
    // 这个功能将由Leon在Sprint 3实现（US-009）
    // ==================== US-009: Download Scroll - Leon ====================
    private void downloadScrollFromList(List<Scroll> scrolls) {
        // Guest 用户检查
        if (currentUser == null || currentUser.isGuest()) {
            showError("Guest users cannot download scrolls. Please login or register.");
            return;
        }

        if (scrolls == null || scrolls.isEmpty()) {
            showError("No scrolls available.");
            return;
        }

        System.out.print("\nEnter scroll number to download (or 0 to cancel): ");
        String input = scanner.nextLine().trim();

        if ("0".equals(input)) {
            return;
        }

        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx < 0 || idx >= scrolls.size()) {
                showError("Invalid scroll number.");
                return;
            }

            Scroll chosen = scrolls.get(idx);

            // 显示选中的 scroll 信息
            System.out.println("\n=== Selected Scroll ===");
            System.out.println("Name: " + chosen.getScrollName());
            System.out.println("ID: " + chosen.getScrollId());
            System.out.println("Size: " + humanSize(chosen.getFileSize()));

            // 询问保存路径
            System.out.print("\nEnter save location (or press Enter for 'downloads/'): ");
            String targetPath = scanner.nextLine().trim();

            if (targetPath.isEmpty()) {
                targetPath = "downloads/";
            }

            // 调用 service 下载
            try {
                scrollService.downloadScroll(
                        chosen.getScrollId(),
                        currentUser.getUserId(),
                        targetPath
                );

                showMessage("Download successful!");
                System.out.println("Scroll ID: " + chosen.getScrollId());
                System.out.println("Download location: " + targetPath);
                System.out.println("New download count: " + (chosen.getDownloadCount() + 1));

            } catch (Exception e) {
                showError("Download failed: " + e.getMessage());
            }

            System.out.print("\nPress Enter to return...");
            scanner.nextLine();

        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
        }
    }


    @Override
    public void showMessage(String message) {
        System.out.println("\n[INFO] " + message);
    }

    @Override
    public void showError(String error) {
        System.out.println("\n[ERROR] " + error);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // ==================== US-010: Search Filters - Kaffa ====================

    private void searchScrollsUI() {
        System.out.println("\n=== Search/Filter Scrolls ===");

        if (scrollService == null) {
            showError("Scroll service not available.");
            return;
        }

        // 收集搜索条件
        System.out.println("Enter search criteria (leave blank to skip):");

        // 按名称搜索
        System.out.print("Scroll name (partial match): ");
        String scrollName = scanner.nextLine().trim();
        if (scrollName.isEmpty()) scrollName = null;

        // 按ID搜索
        System.out.print("Scroll ID (exact match): ");
        String scrollId = scanner.nextLine().trim();
        if (scrollId.isEmpty()) scrollId = null;

        // 按上传者搜索
        System.out.print("Uploader ID: ");
        String uploaderId = scanner.nextLine().trim();
        if (uploaderId.isEmpty()) uploaderId = null;

        // 按日期范围搜索
        System.out.print("Upload date from (yyyy-MM-dd, leave blank to skip): ");
        String startDateStr = scanner.nextLine().trim();
        java.time.LocalDateTime startDate = null;
        if (!startDateStr.isEmpty()) {
            try {
                startDate = java.time.LocalDate.parse(startDateStr).atStartOfDay();
            } catch (Exception e) {
                showError("Invalid date format. Using no start date.");
            }
        }

        System.out.print("Upload date to (yyyy-MM-dd, leave blank to skip): ");
        String endDateStr = scanner.nextLine().trim();
        java.time.LocalDateTime endDate = null;
        if (!endDateStr.isEmpty()) {
            try {
                endDate = java.time.LocalDate.parse(endDateStr).atTime(23, 59, 59);
            } catch (Exception e) {
                showError("Invalid date format. Using no end date.");
            }
        }

        // 执行搜索
        try {
            List<Scroll> results = scrollService.searchScrolls(scrollName, scrollId, uploaderId, startDate, endDate);

            // 显示结果
            System.out.println("\n=== Search Results ===");
            if (results.isEmpty()) {
                System.out.println("No scrolls found matching your criteria.");
            } else {
                System.out.printf("Found %d scroll(s):%n%n", results.size());

                printScrollTableHeader();
                int i = 1;
                for (Scroll s : results) {
                    boolean mine = currentUser != null && currentUser.getUserId() != null
                            && currentUser.getUserId().equals(s.getUploaderId());
                    String name = truncate(nz(s.getScrollName()), 20) + (mine ? " (mine)" : "");
                    System.out.printf("%-3d %-20s %-25s %-10s %-11d %-11d %-19s %-12s%n",
                            i++,
                            truncate(nz(s.getScrollId()), 18),
                            name,
                            humanSize(s.getFileSize()),
                            s.getDownloadCount(),
                            s.getUploadCount(),
                            s.getUploadDate() != null ? s.getUploadDate().format(DATE_FORMATTER) : "N/A",
                            truncate(nz(s.getUploaderId()), 10));
                }
                printScrollTableFooter();
            }
        } catch (Exception e) {
            showError("Search failed: " + e.getMessage());
        }

        System.out.print("\nPress Enter to return...");
        scanner.nextLine();
    }
    private void uploadAvatarUI() {
        System.out.println("\n=== Upload Avatar ===");

        if (currentUser == null || currentUser.isGuest()) {
            showError("Guest users cannot upload avatars");
            return;
        }

        System.out.println("Supported formats: JPG, JPEG, PNG, GIF, BMP");
        System.out.println("Maximum size: 5 MB");
        System.out.println("Tip: Use absolute path (e.g., /Users/yourname/Pictures/image.jpg) or relative path from project root");
        System.out.println();

        System.out.print("Enter image file path (or 0 to cancel): ");
        String imagePath = scanner.nextLine().trim();

        if ("0".equals(imagePath)) {
            return;
        }

        if (imagePath.isEmpty()) {
            showError("File path cannot be empty");
            return;
        }

        // Check if file exists before attempting upload
        java.nio.file.Path path = java.nio.file.Paths.get(imagePath);
        if (!java.nio.file.Files.exists(path)) {
            showError("File not found: " + imagePath);
            System.out.println("Please check:");
            System.out.println("1. File path is correct");
            System.out.println("2. Use absolute path or relative path from project directory");
            System.out.println("3. File extension is: jpg, jpeg, png, gif, or bmp");
            return;
        }

        try {
            User updated = userService.uploadAvatar(currentUser.getUserId(), imagePath);


            currentUser = updated;

            showMessage("Avatar uploaded successfully!");
            System.out.println("Avatar path: " + updated.getAvatarPath());

            // 询问是否预览
            System.out.print("\nPreview avatar now? (y/n): ");
            String preview = scanner.nextLine().trim().toLowerCase();

            if ("y".equals(preview) || "yes".equals(preview)) {
                displayAvatarPreview();
            }

        } catch (IllegalArgumentException e) {
            showError("Invalid image: " + e.getMessage());
            System.out.println("Common issues:");
            System.out.println("- File format not supported (must be JPG, JPEG, PNG, GIF, or BMP)");
            System.out.println("- File too large (max 5 MB)");
            System.out.println("- File path format incorrect");
        } catch (java.io.IOException e) {
            showError("Upload failed: " + e.getMessage());
            System.out.println("Please check file permissions and try again");
        }

        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }


    private void viewAvatarUI() {
        System.out.println("\n=== View Avatar ===");

        if (currentUser == null) {
            showError("Not logged in");
            return;
        }

        if (!currentUser.hasAvatar()) {
            System.out.println("No avatar set.");
            System.out.println("Choose option 5 in My Profile to upload an avatar.");
            System.out.print("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        System.out.println("1. View Avatar Info");
        System.out.println("2. Preview Avatar (ASCII Art)");
        System.out.println("0. Back");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                displayAvatarInfo();
                break;
            case "2":
                displayAvatarPreview();
                break;
            case "0":
                return;
            default:
                showError("Invalid option");
        }

        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }


    private void deleteAvatarUI() {
        System.out.println("\n=== Delete Avatar ===");

        if (currentUser == null || currentUser.isGuest()) {
            showError("Guest users cannot delete avatars");
            return;
        }

        if (!currentUser.hasAvatar()) {
            System.out.println("No avatar to delete.");
            System.out.print("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        System.out.print("Are you sure you want to delete your avatar? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if ("yes".equals(confirm) || "y".equals(confirm)) {
            try {
                User updated = userService.deleteAvatar(currentUser.getUserId());
                currentUser = updated;

                showMessage("Avatar deleted successfully!");

            } catch (Exception e) {
                showError("Failed to delete avatar: " + e.getMessage());
            }
        } else {
            System.out.println("Deletion cancelled.");
        }

        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }


    private void displayAvatarInfo() {
        try {
            String info = userService.getAvatarInfo(currentUser.getUserId());
            System.out.println("\n" + info);
        } catch (Exception e) {
            showError("Failed to get avatar info: " + e.getMessage());
        }
    }


    private void displayAvatarPreview() {
        System.out.println("\n=== Avatar Preview ===");

        try {
            // 生成 ASCII 艺术 (40 字符宽, 20 字符高)
            String ascii = userService.previewAvatar(currentUser.getUserId(), 40, 20);
            System.out.println(ascii);

        } catch (Exception e) {
            showError("Failed to preview avatar: " + e.getMessage());
        }
    }


}
