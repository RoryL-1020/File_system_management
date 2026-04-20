# Rory 实现的功能总结

**角色**: Scrum Master  
**负责的功能**: 用户注册、卷轴上传、查看卷轴、管理员功能

---

## 📋 你实现的功能总览

| Sprint | User Story | 功能 | 主要文件 |
|--------|-----------|------|---------|
| Sprint 1 | US-001 | 用户注册 | UserService.java, InMemoryUserRepository.java |
| Sprint 2 | US-005 | 上传卷轴 | ScrollService.java |
| Sprint 2 | US-008 | 查看卷轴 | ScrollService.java, ConsoleView.java |
| Sprint 3 | US-004 | 管理员功能 | UserService.java, ScrollService.java |

---

## 1️⃣ US-001: 用户注册 (Sprint 1)

### 📍 代码位置
- **Service层**: `UserService.java` - `register()` 方法（第35-67行）
- **Repository层**: `InMemoryUserRepository.java` - 整个类（第1-68行）

### 🔍 核心功能

#### UserService.register() - 6步流程

```java
public User register(String username, String password, String email, 
                    String phoneNumber, String fullName, String userId) {
    // Step 1: 基本验证 - 用户名和密码不能为空
    if (username == null || username.isBlank() || password == null || password.isBlank()) {
        throw new IllegalArgumentException("Username and password cannot be empty.");
    }
    
    // Step 2: 检查用户名是否已被占用
    if (userRepository.existsByUsername(username)) {
        throw new IllegalStateException("Username already exists.");
    }
    
    // Step 3: 检查用户ID是否重复
    if (userRepository.existsByUserId(userId)) {
        throw new IllegalStateException("User ID already exists.");
    }
    
    // Step 4: 验证密码强度
    if (!PasswordUtils.isPasswordStrong(password)) {
        throw new IllegalArgumentException("Password is too weak.");
    }
    
    // Step 5: 加密密码
    String hash = PasswordUtils.hashPassword(password);
    User user = new User(userId == null ? UUID.randomUUID().toString() : userId,
            username, email, fullName);
    user.setPhoneNumber(phoneNumber);
    user.setPasswordHash(hash);
    
    // Step 6: 保存到数据库
    User saved = userRepository.save(user);
    return saved;
}
```

#### InMemoryUserRepository - 数据存储

```java
public class InMemoryUserRepository implements UserRepository {
    // 使用两个Map存储：一个按username，一个按userId
    private final Map<String, User> byUsername = new ConcurrentHashMap<>();
    private final Map<String, User> byUserId = new ConcurrentHashMap<>();
    
    @Override
    public User save(User user) {
        byUsername.put(user.getUsername(), user);
        byUserId.put(user.getUserId(), user);
        return user;
    }
    
    // 其他方法：findByUsername, findByUserId, existsByUsername等
}
```

### 💡 为什么这样写？

1. **6步验证流程**：确保数据完整性和安全性
2. **双重存储**：使用两个Map（byUsername和byUserId）便于快速查找
3. **密码加密**：使用BCrypt，绝不存储明文密码
4. **UUID生成**：自动生成唯一用户ID

### ❓ 可能被问到的问题

**Q: 为什么使用两个Map存储用户？**
**A**: 因为需要支持两种查找方式：按用户名查找（登录时）和按用户ID查找（其他操作）。使用两个Map可以O(1)时间复杂度快速查找，比遍历列表快得多。

**Q: 为什么密码要加密？**
**A**: 这是安全最佳实践。即使数据库被泄露，攻击者也无法获取真实密码。BCrypt是专门为密码设计的哈希算法，包含随机盐，防止彩虹表攻击。

**Q: 注册流程的6个步骤是必须的吗？**
**A**: 是的，每一步都有其必要性：
- Step 1: 防止空数据
- Step 2-3: 确保唯一性
- Step 4: 确保密码安全
- Step 5: 保护用户隐私
- Step 6: 持久化数据

---

## 2️⃣ US-005: 上传卷轴 (Sprint 2)

### 📍 代码位置
- **Service层**: `ScrollService.java` - `uploadScroll()` 方法（第94-130行）

### 🔍 核心功能

```java
public Scroll uploadScroll(String scrollName, String uploaderId, String filePath, long ignoredFileSize) {
    // Step 1: 验证参数
    if (scrollName == null || scrollName.isBlank()) 
        throw new IllegalArgumentException("Scroll name cannot be empty");
    // ... 其他验证
    
    // Step 2: 检查文件是否存在
    Path source = Path.of(filePath);
    if (!Files.exists(source) || !Files.isReadable(source)) {
        throw new IllegalArgumentException("File does not exist or is not readable");
    }
    
    // Step 3: 创建用户目录并生成安全文件名
    try (InputStream in = Files.newInputStream(source)) {
        Path userDir = ensureUserDir(uploaderId);
        String storedName = safeFilename(filePath); // 原名 + UUID
        Path dest = userDir.resolve(storedName);
        
        // Step 4: 复制文件并限制大小（10MB）
        long size = copyWithLimit(in, dest, MAX_BYTES);
        
        // Step 5: 创建Scroll对象
        String scrollId = UUID.randomUUID().toString();
        Scroll scroll = new Scroll(scrollId, scrollName, uploaderId, dest.toString());
        scroll.setFileSize(size);
        
        // Step 6: 检测MIME类型
        String mime = Files.probeContentType(dest);
        if (mime != null) {
            scroll.setMimeType(mime);
        }
        scroll.setUploadedAt(LocalDateTime.now());
        
        // Step 7: 保存到Repository
        return scrollRepository.save(scroll);
    }
}
```

### 💡 为什么这样写？

1. **用户目录隔离**：每个用户有自己的目录，便于管理和权限控制
2. **安全文件名**：使用sanitize和UUID防止文件名冲突和路径遍历攻击
3. **大小限制**：10MB限制防止恶意上传超大文件
4. **MIME类型检测**：自动检测文件类型，便于后续预览功能

### ❓ 可能被问到的问题

**Q: 为什么每个用户有独立的目录？**
**A**: 这样可以：
1. 便于权限控制（用户只能访问自己的文件）
2. 便于管理（文件组织清晰）
3. 便于备份和恢复

**Q: 为什么文件名要加UUID？**
**A**: 防止文件名冲突。如果两个用户上传同名文件，UUID确保文件名唯一，不会覆盖。

**Q: 10MB限制是为什么？**
**A**: 防止DoS攻击。如果允许上传超大文件，可能耗尽服务器存储空间或内存。

---

## 3️⃣ US-008: 查看卷轴 (Sprint 2)

### 📍 代码位置
- **Service层**: `ScrollService.java` - `getAllScrolls()` 和 `getScrollById()` 方法（第141-150行）
- **View层**: `ConsoleView.java` - `viewScrolls()` 方法（第672行开始）

### 🔍 核心功能

```java
// Service层：获取所有卷轴
public List<Scroll> getAllScrolls() {
    logger.info("Get all scrolls called");
    return scrollRepository.findAll();
}

// Service层：根据ID获取卷轴
public Optional<Scroll> getScrollById(String scrollId) {
    logger.info("Get scroll by ID called: {}", scrollId);
    return scrollRepository.findById(scrollId);
}

// View层：显示卷轴列表
private void viewScrolls() {
    List<Scroll> scrolls = scrollService.getAllScrolls();
    // 格式化显示为表格
    // 显示名称、ID、上传者、日期、大小、下载次数等
}
```

### 💡 为什么这样写？

1. **简单直接**：直接调用Repository获取数据，不需要复杂逻辑
2. **Optional使用**：`getScrollById`返回Optional，避免空指针异常
3. **格式化显示**：View层负责格式化，Service层只返回数据

### ❓ 可能被问到的问题

**Q: 为什么`getScrollById`返回Optional而不是直接返回Scroll？**
**A**: 因为可能找不到对应的scroll。如果直接返回Scroll，找不到时返回null，调用者可能忘记检查null导致空指针异常。Optional强制调用者处理"找不到"的情况。

**Q: 查看功能为什么这么简单？**
**A**: 因为查看功能主要是数据展示，不需要复杂的业务逻辑。复杂的逻辑（如搜索、过滤）在US-010中实现。

---

## 4️⃣ US-004: 管理员功能 (Sprint 3)

### 📍 代码位置
- **Service层**: `UserService.java` - 管理员相关方法（第288-427行）
- **Service层**: `ScrollService.java` - 统计相关方法（第489-530行）

### 🔍 核心功能

#### 4.1 创建管理员账户

```java
// 方法1：Bootstrap版本（系统初始化时用）
public User createAdminUser(String username, String password, String email,
                            String phoneNumber, String fullName, String userId) {
    // 验证和创建逻辑（类似register）
    // 关键：设置 userType = ADMIN
    user.setUserType(User.UserType.ADMIN);
    return userRepository.save(user);
}

// 方法2：授权版本（需要现有admin授权）
public User createAdminUser(String username, String password, String email,
                            String phoneNumber, String fullName, String userId,
                            String adminId) {
    // 验证admin权限
    User admin = userRepository.findByUserId(adminId)
        .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
    if (!admin.isAdmin()) {
        throw new IllegalStateException("Only admin can create admin user");
    }
    // 调用上面的方法创建
    return createAdminUser(username, password, email, phoneNumber, fullName, userId);
}
```

#### 4.2 管理员创建普通用户

```java
public User createUserByAdmin(String username, String password, String email,
                              String phoneNumber, String fullName, String userId,
                              String adminId) {
    // 验证admin权限
    User admin = userRepository.findByUserId(adminId)
        .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
    if (!admin.isAdmin()) {
        throw new IllegalStateException("Only admin can create users");
    }
    
    // 创建普通用户（userType = REGULAR）
    // ... 验证和创建逻辑
    user.setUserType(User.UserType.REGULAR);
    return userRepository.save(user);
}
```

#### 4.3 删除用户

```java
public void deleteUser(String targetUserId, String adminId) {
    // 验证admin权限
    User admin = userRepository.findByUserId(adminId)
        .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
    if (!admin.isAdmin()) {
        throw new IllegalStateException("Only admin can delete users");
    }
    
    // 防止管理员删除自己
    if (adminId.equals(targetUserId)) {
        throw new IllegalStateException("Admin cannot delete themselves");
    }
    
    // 执行删除
    userRepository.deleteByUserId(targetUserId);
}
```

#### 4.4 查看所有用户

```java
public List<User> getAllUsersForAdmin(String adminId) {
    // 验证admin权限
    User admin = userRepository.findByUserId(adminId)
        .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
    if (!admin.isAdmin()) {
        throw new IllegalStateException("Only admin can view all users");
    }
    
    return userRepository.findAll();
}
```

#### 4.5 卷轴统计

```java
// 单个卷轴统计
public Map<String, Object> getScrollStats(String scrollId) {
    Scroll scroll = scrollRepository.findById(scrollId)
        .orElseThrow(() -> new IllegalArgumentException("Scroll not found"));
    
    Map<String, Object> stats = new HashMap<>();
    stats.put("scrollId", scroll.getScrollId());
    stats.put("scrollName", scroll.getScrollName());
    stats.put("uploaderId", scroll.getUploaderId());
    stats.put("uploadCount", scroll.getUploadCount());
    stats.put("downloadCount", scroll.getDownloadCount());
    stats.put("fileSize", scroll.getFileSize());
    // ... 更多统计信息
    return stats;
}

// 所有卷轴统计
public List<Map<String, Object>> getAllScrollStats() {
    List<Scroll> all = scrollRepository.findAll();
    List<Map<String, Object>> list = new ArrayList<>();
    for (Scroll s : all) {
        Map<String, Object> m = new HashMap<>();
        // 添加每个scroll的统计信息
        list.add(m);
    }
    return list;
}
```

### 💡 为什么这样写？

1. **权限验证**：每个管理员操作都先验证权限，确保安全性
2. **防止自删除**：管理员不能删除自己，防止系统无管理员
3. **统计信息**：返回Map格式，便于前端展示
4. **Bootstrap版本**：系统初始化时需要创建第一个admin，此时没有admin来授权

### ❓ 可能被问到的问题

**Q: 为什么需要两个版本的createAdminUser？**
**A**: 
- **Bootstrap版本**：系统初始化时，还没有admin，所以不需要授权
- **授权版本**：系统运行后，创建新admin需要现有admin授权，确保安全性

**Q: 为什么管理员不能删除自己？**
**A**: 防止系统变成没有管理员的状态。如果最后一个admin删除自己，系统就无法管理了。

**Q: 统计信息为什么返回Map而不是对象？**
**A**: Map更灵活，可以动态添加字段，便于扩展。而且便于前端直接使用，不需要额外的序列化。

**Q: 如何确保只有admin能执行这些操作？**
**A**: 每个方法都先验证`admin.isAdmin()`，如果不是admin就抛出异常。这是**防御性编程**的体现。

---

## 🎯 Q&A 准备 - 常见问题

### 关于用户注册

**Q: 注册流程的6个步骤是必须的吗？**
**A**: 是的，每一步都有其必要性：
1. **基本验证**：防止空数据
2. **用户名唯一性**：确保每个用户名只对应一个账户
3. **用户ID唯一性**：确保系统内部ID唯一
4. **密码强度验证**：确保密码安全
5. **密码加密**：保护用户隐私
6. **保存数据**：持久化用户信息

**Q: 为什么使用InMemoryUserRepository而不是数据库？**
**A**: 
1. **开发阶段**：内存存储更简单，不需要配置数据库
2. **易于测试**：测试时不需要数据库环境
3. **快速原型**：可以快速验证功能
4. **后续扩展**：可以轻松替换为数据库实现（因为使用了Repository接口）

### 关于文件上传

**Q: 上传文件时为什么要限制大小？**
**A**: 
1. **防止DoS攻击**：防止恶意用户上传超大文件耗尽服务器资源
2. **保护存储空间**：确保服务器有足够空间
3. **提高性能**：大文件上传和存储都会影响性能

**Q: 为什么每个用户有独立的目录？**
**A**: 
1. **权限控制**：用户只能访问自己的文件
2. **便于管理**：文件组织清晰，便于查找和维护
3. **便于备份**：可以按用户备份数据

### 关于管理员功能

**Q: 管理员功能中最重要的是什么？**
**A**: **权限验证**。每个管理员操作都必须先验证权限，确保只有admin能执行。这是系统安全的基础。

**Q: 如何防止权限绕过？**
**A**: 
1. **Service层验证**：所有权限检查在Service层，即使有人直接调用Service方法也会被拒绝
2. **双重验证**：View层和Service层都检查权限
3. **日志记录**：记录所有管理员操作，便于审计

**Q: 统计功能的作用是什么？**
**A**: 
1. **系统监控**：管理员可以了解系统使用情况
2. **数据分析**：了解哪些scroll受欢迎（下载次数多）
3. **资源管理**：了解存储使用情况（文件大小统计）

---

## 📝 快速记忆要点

### 用户注册（US-001）
- **6步流程**：验证 → 检查唯一性 → 验证密码强度 → 加密密码 → 创建用户 → 保存
- **关键点**：密码必须加密，使用BCrypt算法

### 上传卷轴（US-005）
- **7步流程**：验证参数 → 检查文件 → 创建目录 → 生成安全文件名 → 复制文件（限制大小）→ 创建Scroll对象 → 保存
- **关键点**：10MB限制，用户目录隔离，安全文件名

### 查看卷轴（US-008）
- **简单直接**：调用Repository获取数据，View层格式化显示
- **关键点**：使用Optional避免空指针异常

### 管理员功能（US-004）
- **5个核心方法**：创建admin、创建用户、删除用户、查看所有用户、统计信息
- **关键点**：每个方法都先验证权限，防止自删除

---

## 🎤 演示时的说话要点

### 演示注册功能时：
"这是用户注册功能。系统会验证用户名唯一性、密码强度，然后使用BCrypt加密密码。密码绝不会以明文存储，确保安全性。"

### 演示上传功能时：
"这是文件上传功能。系统会为每个用户创建独立目录，生成安全的文件名（使用UUID防止冲突），并限制文件大小为10MB，防止恶意上传。"

### 演示查看功能时：
"这是查看卷轴功能。用户可以查看所有卷轴列表，包括名称、ID、上传者、日期、大小等信息。Guest用户也可以查看。"

### 演示管理员功能时：
"这是管理员功能。管理员可以查看所有用户、创建用户、删除用户、查看统计信息。每个操作都先验证管理员权限，确保安全性。管理员不能删除自己，防止系统无管理员。"

---

**文档创建日期**: 2025-11-02  
**准备人**: Rory (Scrum Master)  
**用途**: Q&A准备和代码逻辑理解


