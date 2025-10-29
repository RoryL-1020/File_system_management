package com.vsas.view;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;

import com.vsas.model.Scroll;
import com.vsas.model.User;
import com.vsas.service.ScrollService;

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
    System.out.println("3. Search/Filter scrolls (Coming in Sprint 3)");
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
            System.out.println("\n[INFO] Search functionality will be available in Sprint 3.");
            System.out.println("Press Enter to return...");
            scanner.nextLine();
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

    private void myProfile() {
        System.out.println("\n=== My Profile ===");
    
        if (currentUser == null) {
            showError("No user logged in.");
            System.out.println("Press Enter to return...");
            scanner.nextLine();
            return;
        }
    
        System.out.println("Full Name   : " + nz(currentUser.getFullName()));
        System.out.println("Username    : " + nz(currentUser.getUsername()));
        System.out.println("Email       : " + nz(currentUser.getEmail()));
        System.out.println("Phone       : " + nz(currentUser.getPhoneNumber()));
        System.out.println("User ID     : " + nz(currentUser.getUserId()));
        System.out.println("User Type   : " + nz(String.valueOf(currentUser.getUserType())));
        System.out.println("-------------------------------------------");
    
        System.out.println("1. Edit Profile (Not implemented yet)");
        System.out.println("2. Return to Main Menu");
        System.out.print("Select option: ");
    
        String choice = scanner.nextLine().trim();
        if ("1".equals(choice)) {
            System.out.println("\nProfile editing will be available in Sprint 3.");
            System.out.println("Press Enter to return...");
            scanner.nextLine();
        }
    }

    private void logout() {
        currentUser = null;
        showMessage("You have been logged out successfully.");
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
    private void downloadScrollFromList(List<Scroll> scrolls) {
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
            
            // TODO: Leon实现 - US-009 Download功能
            System.out.println("\n[INFO] Download functionality will be implemented by Leon in Sprint 3.");
            System.out.println("Selected scroll: " + chosen.getScrollName());
            System.out.println("Scroll ID: " + chosen.getScrollId());
            System.out.println("\nThis will:");
            System.out.println("1. Copy the file to your specified location");
            System.out.println("2. Increment the download count");
            System.out.println("3. Show download progress/success message");
            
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
}
