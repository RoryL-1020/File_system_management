package com.vsas.view;

import com.vsas.model.Scroll;
import com.vsas.model.User;
import com.vsas.service.ScrollService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

// ConsoleView - 控制台UI实现类
// 负责所有的用户交互界面，包括菜单、输入、显示等
public class ConsoleView implements MainView {
    private Scanner scanner;
    private User currentUser;  // 当前登录的用户，null表示未登录
    private boolean running;   // 控制主循环是否继续
    private ScrollService scrollService;  // Sprint 2新加的，用于scroll操作
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    // 设置ScrollService - 从MainController注入进来的
    public void setScrollService(ScrollService scrollService) {
        this.scrollService = scrollService;
    }

    @Override
    public void display() {
        showWelcomeMessage();
        while (running) {
            if (currentUser == null || currentUser.isGuest()) {
                showGuestMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showWelcomeMessage() {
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
        System.out.println("\n=== Registration ===");
        System.out.println("(Registration functionality to be implemented by Scrum Master)");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    @Override
    public void showMainMenu() {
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
        if (currentUser != null) {
            System.out.println("Status: Guest User");
        }
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Browse as Guest");
        System.out.println("4. View Scrolls (Guest)");
        System.out.println("5. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine();
        handleGuestMenuChoice(choice);
    }

    private void handleGuestMenuChoice(String choice) {
        switch (choice) {
            case "1":
                showLoginView();
                break;
            case "2":
                showRegistrationView();
                break;
            case "3":
                browseAsGuest();
                break;
            case "4":
                if (currentUser != null && currentUser.isGuest()) {
                    viewScrollsAsGuest();
                } else {
                    showMessage("Please browse as guest first!");
                }
                break;
            case "5":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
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
                break;
            case "6":
                exitApplication();
                break;
            default:
                showError("Invalid option. Please try again.");
        }
    }

    private void browseAsGuest() {
        currentUser = new User();
        currentUser.setFullName("Guest User");
        showMessage("You are now browsing as a guest. You can view scrolls but cannot upload or download.");
    }

    private void viewScrollsAsGuest() {
        System.out.println("\n=== View Scrolls (Guest Mode) ===");
        System.out.println("Scroll listing will be implemented in Sprint 2.");
        System.out.println("As a guest, you can only preview scrolls.");
        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }

    private void viewScrolls() {
        System.out.println("\n=== View Scrolls ===");
        System.out.println("Full scroll functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void uploadScroll() {
        System.out.println("\n=== Upload Scroll ===");
        System.out.println("Upload functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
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
        System.out.println("─────────────────────────────────────────────────────────────────");
        for (int i = 0; i < myScrolls.size(); i++) {
            Scroll scroll = myScrolls.get(i);
            System.out.printf("%d. %s%n", i + 1, scroll.getScrollName());  // 编号从1开始
            System.out.printf("   ID: %s%n", scroll.getScrollId());
            System.out.printf("   Uploaded: %s%n", scroll.getUploadDate().format(DATE_FORMATTER));
            System.out.printf("   Last Modified: %s%n", scroll.getLastModified().format(DATE_FORMATTER));
            System.out.printf("   Downloads: %d%n", scroll.getDownloadCount());
            System.out.println("─────────────────────────────────────────────────────────────────");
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

    private void myProfile() {
        System.out.println("\n=== My Profile ===");
        System.out.println("Profile functionality will be implemented in Sprint 2.");
        System.out.println("Press Enter to return...");
        scanner.nextLine();
    }

    private void logout() {
        currentUser = null;
        showMessage("You have been logged out successfully.");
    }

    private void exitApplication() {
        showMessage("Thank you for using VSAS. Goodbye!");
        running = false;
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
}
