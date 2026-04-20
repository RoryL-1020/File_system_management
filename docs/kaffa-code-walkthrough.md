# Kaffa 代码逻辑快速讲解 - Q&A准备

本文档帮你快速理解你负责的代码逻辑，准备Q&A。

---

## 📋 你负责的功能总览

| Sprint | User Story | 功能 | 主要文件 |
|--------|-----------|------|---------|
| Sprint 1 | US-003 | Guest Access | ConsoleView.java |
| Sprint 2 | US-006 | Edit Scroll | ScrollService.java, ConsoleView.java |
| Sprint 2 | US-007 | Delete Scroll | ScrollService.java, ConsoleView.java |
| Sprint 2 | US-008 | View Scrolls | ConsoleView.java |
| Sprint 3 | US-010 | Search Filters | ScrollService.java, ScrollRepository.java, ConsoleView.java |
| Sprint 3 | US-012 | Update Profile | UserService.java, ConsoleView.java |

---

## 1️⃣ US-006: Edit Scroll（编辑卷轴）

### 📍 代码位置
- **Service层**: `ScrollService.java` - `updateScroll()` 方法（第161-195行）
- **View层**: `ConsoleView.java` - `editScroll()` 方法（第936-959行）

### 🔍 核心逻辑（3步）

```java
// Step 1: 验证参数（防御性编程）
if (scrollId == null || scrollId.isBlank()) {
    throw new IllegalArgumentException("Scroll ID cannot be empty");
}
// ... 其他参数验证

// Step 2: 找到scroll并检查权限（安全关键！）
Scroll scroll = scrollRepository.findById(scrollId)
    .orElseThrow(() -> new IllegalArgumentException("Scroll not found"));

// 重要！只有owner才能编辑
if (!scroll.getUploaderId().equals(currentUserId)) {
    throw new IllegalStateException("You can only edit your own scrolls");
}

// Step 3: 更新并保存
scroll.setScrollName(newScrollName);
scroll.setLastModified(LocalDateTime.now());
return scrollRepository.save(scroll);
```

### 💡 为什么这样写？

1. **权限检查在Service层**：不在View层检查，确保安全性
2. **使用异常处理**：清晰的错误信息，便于调试
3. **更新时间戳**：记录修改时间，便于追踪

### ❓ 可能被问到的问题

**Q: 为什么权限检查在Service层而不是View层？**
**A**: 因为Service层是业务逻辑层，所有操作都必须经过这里。如果只在View层检查，有人直接调用Service方法就能绕过检查。这是**防御性编程**的体现。

**Q: 如果用户尝试编辑别人的scroll会怎样？**
**A**: 系统会抛出`IllegalStateException`异常，显示"You can only edit your own scrolls"，并记录警告日志。这样既保护了数据安全，又便于审计。

**Q: 为什么需要更新`lastModified`时间戳？**
**A**: 这样可以追踪每个scroll的最后修改时间，便于用户了解哪些scroll最近被更新过，也便于管理员进行审计。

---

## 2️⃣ US-007: Delete Scroll（删除卷轴）

### 📍 代码位置
- **Service层**: `ScrollService.java` - `deleteScroll()` 方法（第220-252行）
- **View层**: `ConsoleView.java` - `deleteScroll()` 方法（第987-1011行）

### 🔍 核心逻辑（4步）

```java
// Step 1: 验证参数
if (scrollId == null || scrollId.isBlank()) {
    throw new IllegalArgumentException("Scroll ID cannot be empty");
}

// Step 2: 找到scroll
Scroll scroll = scrollRepository.findById(scrollId)
    .orElseThrow(() -> new IllegalArgumentException("Scroll not found"));

// Step 3: 权限检查（和编辑一样）
if (!scroll.getUploaderId().equals(currentUserId)) {
    throw new IllegalStateException("You can only delete your own scrolls");
}

// Step 4: 执行删除
boolean deleted = scrollRepository.deleteById(scrollId);
if (deleted) {
    logger.info("Scroll deleted successfully");
} else {
    throw new IllegalStateException("Failed to delete scroll");
}
```

### 💡 为什么这样写？

1. **UI层有确认提示**：删除是不可逆操作，需要用户确认（yes/no）
2. **双重保护**：UI层确认 + Service层权限检查
3. **日志记录**：记录删除操作，便于审计

### ❓ 可能被问到的问题

**Q: 删除操作为什么需要确认？**
**A**: 因为删除是不可逆的，一旦删除就无法恢复。确认提示可以防止用户误操作，这是**用户体验**和**数据安全**的考虑。

**Q: 如果删除失败会怎样？**
**A**: 系统会抛出`IllegalStateException`异常，显示"Failed to delete scroll"，并记录错误日志。这样用户可以知道操作失败，而不是静默失败。

**Q: 删除操作会删除文件吗？**
**A**: 目前只删除Repository中的记录。文件系统上的文件可能需要额外的清理逻辑，这取决于具体的存储实现。

---

## 3️⃣ US-010: Search Filters（搜索过滤）

### 📍 代码位置
- **Repository层**: `InMemoryScrollRepository.java` - 3个搜索方法（第62-98行）
- **Service层**: `ScrollService.java` - `searchScrolls()` 方法（第446-487行）
- **View层**: `ConsoleView.java` - `searchScrollsUI()` 方法（第1461行开始）

### 🔍 核心逻辑（分层实现）

#### Repository层：3个基础搜索方法

```java
// 1. 按名称模糊搜索（不区分大小写）
public List<Scroll> findByScrollNameContaining(String name) {
    String lowerCaseName = name.toLowerCase();
    return scrolls.values().stream()
        .filter(scroll -> scroll.getScrollName().toLowerCase().contains(lowerCaseName))
        .collect(Collectors.toList());
}

// 2. 按ID精确搜索
public List<Scroll> findByScrollIdExact(String scrollId) {
    return scrolls.values().stream()
        .filter(scroll -> scrollId.equals(scroll.getScrollId()))
        .collect(Collectors.toList());
}

// 3. 按日期范围搜索
public List<Scroll> findByUploadDateBetween(LocalDateTime start, LocalDateTime end) {
    return scrolls.values().stream()
        .filter(scroll -> {
            LocalDateTime uploadDate = scroll.getUploadDate();
            return uploadDate != null 
                && !uploadDate.isBefore(start) 
                && !uploadDate.isAfter(end);
        })
        .collect(Collectors.toList());
}
```

#### Service层：组合多个搜索条件

```java
public List<Scroll> searchScrolls(String scrollName, String scrollId, 
                                  String uploaderId, LocalDateTime startDate, 
                                  LocalDateTime endDate) {
    // 从所有scrolls开始
    List<Scroll> results = scrollRepository.findAll();
    
    // 按名称过滤（如果提供）
    if (scrollName != null && !scrollName.isBlank()) {
        List<Scroll> nameMatches = scrollRepository.findByScrollNameContaining(scrollName);
        results = results.stream()
            .filter(nameMatches::contains)
            .collect(Collectors.toList());
    }
    
    // 按ID过滤（如果提供）
    if (scrollId != null && !scrollId.isBlank()) {
        // ... 类似逻辑
    }
    
    // 按上传者过滤
    if (uploaderId != null && !uploaderId.isBlank()) {
        results = results.stream()
            .filter(scroll -> uploaderId.equals(scroll.getUploaderId()))
            .collect(Collectors.toList());
    }
    
    // 按日期范围过滤
    if (startDate != null && endDate != null) {
        // ... 类似逻辑
    }
    
    return results;  // 返回满足所有条件的scrolls
}
```

### 💡 为什么这样写？

1. **分层设计**：Repository层提供基础搜索，Service层组合条件
2. **灵活组合**：用户可以只用一个条件，也可以组合多个条件
3. **AND逻辑**：所有条件都是AND关系，必须同时满足
4. **空值处理**：如果某个条件为空，就跳过该过滤

### ❓ 可能被问到的问题

**Q: 为什么搜索是AND逻辑而不是OR逻辑？**
**A**: 因为用户通常想要精确查找。比如用户输入名称"Ancient"和上传者"user123"，他们想要的是名称包含"Ancient"**并且**是user123上传的scroll。如果使用OR逻辑，结果会太多，不够精确。

**Q: 为什么名称搜索不区分大小写？**
**A**: 因为用户可能不记得确切的大小写。比如用户输入"ancient"应该能找到"Ancient Wisdom Scroll"，这样用户体验更好。

**Q: 如果用户不输入任何搜索条件会怎样？**
**A**: 会返回所有scrolls，因为所有条件都是可选的。这样用户可以先查看所有scrolls，然后根据需要添加过滤条件。

**Q: 搜索性能如何？**
**A**: 目前使用内存存储，搜索很快。如果数据量很大，可以考虑使用数据库索引优化。但当前实现已经足够满足需求。

---

## 4️⃣ US-012: Update User Profile（更新用户资料）

### 📍 代码位置
- **Service层**: `UserService.java` - 4个更新方法（第116-277行）
  - `updatePassword()` - 更新密码
  - `updateEmail()` - 更新邮箱
  - `updatePhone()` - 更新电话
  - `updateFullName()` - 更新姓名
- **View层**: `ConsoleView.java` - 5个UI方法（第1014-1230行）

### 🔍 核心逻辑（以更新密码为例）

```java
public User updatePassword(String userId, String oldPassword, String newPassword) {
    // Step 1: 参数验证
    if (userId == null || userId.isBlank()) {
        throw new IllegalArgumentException("User ID cannot be empty");
    }
    // ... 其他参数验证
    
    // Step 2: 查找用户
    User user = userRepository.findByUserId(userId)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
    
    // Step 3: 验证旧密码（安全关键！）
    if (!PasswordUtils.verifyPassword(oldPassword, user.getPasswordHash())) {
        throw new IllegalArgumentException("Old password is incorrect");
    }
    
    // Step 4: 验证新密码强度
    if (!PasswordUtils.isPasswordStrong(newPassword)) {
        throw new IllegalArgumentException("New password is too weak");
    }
    
    // Step 5: 加密新密码并更新
    String newHash = PasswordUtils.hashPassword(newPassword);
    user.setPasswordHash(newHash);
    user.setUpdatedAt(LocalDateTime.now());
    
    return userRepository.save(user);
}
```

### 💡 为什么这样写？

1. **验证旧密码**：防止别人在用户不知情的情况下修改密码
2. **验证新密码强度**：确保新密码符合安全要求
3. **密码加密**：新密码必须加密后存储，绝不存储明文
4. **更新时间戳**：记录修改时间

### ❓ 可能被问到的问题

**Q: 为什么更新密码需要验证旧密码？**
**A**: 这是**安全最佳实践**。如果不需要旧密码，任何人只要知道用户ID就能修改密码，这非常危险。验证旧密码可以确保是用户本人操作。

**Q: 更新邮箱时为什么要检查唯一性？**
**A**: 因为邮箱通常用于找回密码等操作，必须唯一。如果允许重复邮箱，可能会导致安全问题。

**Q: 为什么每个更新方法都要更新`updatedAt`时间戳？**
**A**: 这样可以追踪用户资料的最后修改时间，便于审计和了解用户活跃度。

**Q: 更新资料后，为什么需要更新`currentUser`对象？**
**A**: 因为`currentUser`是View层缓存的用户对象。如果不更新，界面上显示的还是旧信息。更新后，用户立即能看到最新的信息。

---

## 5️⃣ US-003: Guest Access（访客访问）

### 📍 代码位置
- **View层**: `ConsoleView.java` - `showGuestModeMenu()` 方法（第178-230行）

### 🔍 核心逻辑

```java
private void showGuestModeMenu() {
    System.out.println("\n=== Guest Menu ===");
    System.out.println("Access Restricted - Read-Only Mode");
    System.out.println("1. Guest View Scrolls");
    System.out.println("2. Preview Scrolls");
    System.out.println("3. Exit Guest Mode");
    
    String choice = scanner.nextLine().trim();
    handleGuestModeMenuChoice(choice);
}

private void handleGuestModeMenuChoice(String choice) {
    switch (choice) {
        case "1":
            viewScrollsAsGuest();  // 只能查看，不能操作
            break;
        case "2":
            previewScrollsAsGuest();  // 只能预览
            break;
        case "3":
            currentUser = null;  // 退出访客模式
            stopDisplay();
            break;
    }
}
```

### 💡 为什么这样写？

1. **权限限制**：Guest用户只能查看和预览，不能上传、下载、编辑、删除
2. **清晰的UI提示**：明确显示"Access Restricted - Read-Only Mode"
3. **简单的退出机制**：设置`currentUser = null`即可退出

### ❓ 可能被问到的问题

**Q: Guest用户和普通用户有什么区别？**
**A**: Guest用户是临时用户，不需要注册登录，但权限受限，只能查看和预览scrolls。普通用户需要注册登录，可以上传、下载、编辑、删除自己的scrolls。

**Q: 如何实现Guest用户的权限限制？**
**A**: 在View层检查`currentUser.isGuest()`，如果是Guest，就不显示上传、下载等选项。在Service层也会检查，即使有人直接调用Service方法，也会被拒绝。

---

## 🎯 Q&A 准备 - 常见问题

### 关于代码设计

**Q: 为什么使用分层架构？**
**A**: 分层架构（View-Controller-Service-Repository）有以下好处：
1. **职责分离**：每层只负责自己的事情，代码更清晰
2. **易于测试**：可以单独测试每一层
3. **易于维护**：修改一层不影响其他层
4. **易于扩展**：可以轻松替换实现（比如从内存存储改为数据库）

**Q: 为什么权限检查在Service层？**
**A**: 因为Service层是业务逻辑层，所有操作都必须经过这里。如果只在View层检查，有人直接调用Service方法就能绕过检查。这是**防御性编程**的体现。

**Q: 为什么使用异常而不是返回错误码？**
**A**: 因为异常可以携带详细的错误信息，而且可以中断执行流程。如果使用错误码，需要在每个调用点检查，代码会很繁琐。

### 关于你负责的功能

**Q: 你负责了哪些功能？**
**A**: 我负责了：
- Sprint 1: Guest Access（访客访问）
- Sprint 2: Edit Scroll（编辑卷轴）、Delete Scroll（删除卷轴）、View Scrolls（查看卷轴）
- Sprint 3: Search Filters（搜索过滤）、Update Profile（更新资料）

**Q: 这些功能中最有挑战性的是什么？**
**A**: 搜索过滤功能最有挑战性，因为需要：
1. 设计灵活的搜索接口
2. 实现多个搜索条件的组合
3. 处理各种边界情况（空值、无效输入等）
4. 确保搜索性能

**Q: 你是如何确保代码质量的？**
**A**: 
1. **测试驱动**：先写测试，再写代码
2. **代码审查**：团队成员互相审查代码
3. **防御性编程**：验证所有输入，处理所有异常
4. **日志记录**：记录关键操作，便于调试

### 关于团队协作

**Q: 作为Product Owner，你如何平衡产品管理和代码开发？**
**A**: 
1. **时间分配**：Sprint Planning和Review时专注于产品管理，开发时专注于代码
2. **优先级管理**：根据用户价值和团队能力确定优先级
3. **沟通协调**：与团队成员保持密切沟通，确保需求理解一致

**Q: 你如何与其他成员协作？**
**A**: 
1. **每日站会**：分享进度和遇到的问题
2. **代码审查**：互相审查代码，确保质量
3. **GitHub协作**：使用Pull Request和Issue跟踪任务
4. **及时沟通**：遇到问题及时讨论解决

---

## 📝 快速记忆要点

### 编辑卷轴（US-006）
- **3步流程**：验证参数 → 检查权限 → 更新保存
- **关键点**：权限检查在Service层，只有owner能编辑

### 删除卷轴（US-007）
- **4步流程**：验证参数 → 找到scroll → 检查权限 → 执行删除
- **关键点**：UI层有确认提示，删除不可逆

### 搜索过滤（US-010）
- **分层实现**：Repository层提供基础搜索，Service层组合条件
- **关键点**：AND逻辑，所有条件必须同时满足

### 更新资料（US-012）
- **4个方法**：密码、邮箱、电话、姓名
- **关键点**：密码需要验证旧密码，所有更新都需要验证

### 访客访问（US-003）
- **权限限制**：只能查看和预览，不能操作
- **关键点**：清晰的UI提示，简单的退出机制

---

## 🎤 演示时的说话要点

### 演示编辑功能时：
"这是编辑卷轴功能。用户可以编辑自己上传的卷轴名称。系统会检查权限，确保用户只能编辑自己的卷轴。如果尝试编辑别人的卷轴，系统会拒绝并显示错误信息。"

### 演示删除功能时：
"这是删除卷轴功能。删除是不可逆操作，所以系统会要求用户确认。同样，只有卷轴的所有者才能删除。"

### 演示搜索功能时：
"这是搜索过滤功能。用户可以按名称、ID、上传者、日期范围搜索。所有条件都是可选的，可以组合使用。搜索是AND逻辑，返回同时满足所有条件的卷轴。"

### 演示更新资料功能时：
"这是更新用户资料功能。用户可以更新密码、邮箱、电话和姓名。更新密码时需要验证旧密码，确保安全性。所有更新都会验证输入格式，确保数据完整性。"

---

**文档创建日期**: 2025-11-02  
**准备人**: Kaffa (Product Owner)  
**用途**: Q&A准备和代码逻辑理解


