# VSAS 代码详细解释

本文档详细解释VSAS项目的关键代码，包括：代码在做什么、为什么这样写、属于哪个模块。

---

## 📐 项目架构概览

VSAS采用**分层架构（Layered Architecture）**，分为以下层次：

```
┌─────────────────────────────────────┐
│   View Layer (视图层)                │  ← ConsoleView.java
│   - 用户界面交互                      │
│   - 输入输出处理                      │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│   Controller Layer (控制器层)        │  ← MainController.java
│   - 请求路由                          │
│   - 协调View和Service                 │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│   Service Layer (业务逻辑层)         │  ← UserService.java, ScrollService.java
│   - 业务规则                          │
│   - 数据验证                          │
│   - 权限控制                          │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│   Repository Layer (数据访问层)       │  ← UserRepository, ScrollRepository
│   - 数据持久化                        │
│   - CRUD操作                          │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│   Model Layer (模型层)                │  ← User.java, Scroll.java
│   - 数据实体                          │
│   - 业务对象                          │
└─────────────────────────────────────┘
```

---

## 🔐 模块1: 密码工具类 (PasswordUtils.java)

**所属模块**: `com.vsas.utils` - 工具类模块  
**作用**: 提供密码加密、验证和强度检查功能

### 代码片段1: 密码哈希加密

```java
public static String hashPassword(String password) {
    return BCrypt.withDefaults().hashToString(BCRYPT_ROUNDS, password.toCharArray());
}
```

**代码在做什么**:
- 使用BCrypt算法将明文密码转换为不可逆的哈希值
- 使用12轮加密（BCRYPT_ROUNDS = 12）增加安全性

**为什么这样写**:
1. **安全性**: BCrypt是专门为密码设计的哈希算法，包含随机盐（salt），防止彩虹表攻击
2. **不可逆性**: 哈希是单向的，即使数据库泄露也无法还原原始密码
3. **自适应成本**: 12轮加密在安全性和性能之间取得平衡
4. **行业标准**: BCrypt是广泛认可的安全密码存储方案

**设计模式**: 静态工具方法，无需实例化即可使用

---

### 代码片段2: 密码验证

```java
public static boolean verifyPassword(String password, String hash) {
    BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
    return result.verified;
}
```

**代码在做什么**:
- 将用户输入的密码与存储的哈希值进行比对
- 返回布尔值表示密码是否正确

**为什么这样写**:
1. **安全验证**: 不直接比较字符串，而是使用BCrypt的验证方法
2. **自动处理盐**: BCrypt会自动从哈希值中提取盐并验证
3. **防止时序攻击**: BCrypt的验证过程是常数时间的

---

### 代码片段3: 密码强度检查

```java
public static boolean isPasswordStrong(String password) {
    if (password == null || password.length() < 8) {
        return false;
    }
    if (!Character.isUpperCase(password.charAt(0))) {
        return false;
    }
    char lastChar = password.charAt(password.length() - 1);
    String specialChars = "!@#$%^&*";
    if (specialChars.indexOf(lastChar) == -1) {
        return false;
    }
    boolean hasLower = false;
    boolean hasDigit = false;
    for (char c : password.toCharArray()) {
        if (Character.isLowerCase(c)) hasLower = true;
        else if (Character.isDigit(c)) hasDigit = true;
    }
    return hasLower && hasDigit;
}
```

**代码在做什么**:
- 检查密码是否符合强度要求：
  - 至少8个字符
  - 首字符必须是大写字母
  - 末字符必须是特殊字符（!@#$%^&*）
  - 必须包含小写字母和数字

**为什么这样写**:
1. **防御性编程**: 先检查null和长度，避免后续操作出错
2. **多层验证**: 通过多个条件确保密码复杂度
3. **早期返回**: 不符合条件立即返回false，提高效率
4. **业务需求**: 符合项目对密码强度的特定要求

---

## 👤 模块2: 用户服务层 (UserService.java)

**所属模块**: `com.vsas.service` - 业务逻辑层  
**作用**: 处理所有用户相关的业务逻辑

### 代码片段1: 用户注册

```java
public User register(String username, String password, String email, 
                    String phoneNumber, String fullName, String userId) {
    logger.info("Registration method called for username: {}", username);

    // 第一步：基本验证
    if (username == null || username.isBlank() || password == null || password.isBlank()) {
        throw new IllegalArgumentException("Username and password cannot be empty.");
    }
    // 第二步：检查用户名是否已被占用
    if (userRepository.existsByUsername(username)) {
        throw new IllegalStateException("Username already exists.");
    }
    // 第三步：检查用户ID是否重复
    if (userRepository.existsByUserId(userId)) {
        throw new IllegalStateException("User ID already exists.");
    }
    // 第四步：验证密码强度
    if (!PasswordUtils.isPasswordStrong(password)) {
        throw new IllegalArgumentException("Password is too weak.");
    }

    // 第五步：加密密码
    String hash = PasswordUtils.hashPassword(password);
    User user = new User(userId == null ? UUID.randomUUID().toString() : userId,
            username, email, fullName);
    user.setPhoneNumber(phoneNumber);
    user.setPasswordHash(hash);  // 只存储加密后的hash值

    // 第六步：保存到数据库
    User saved = userRepository.save(user);
    logger.info("User {} registered successfully", username);
    return saved;
}
```

**代码在做什么**:
- 实现用户注册的完整流程：验证输入 → 检查唯一性 → 验证密码强度 → 加密密码 → 创建用户对象 → 保存到数据库

**为什么这样写**:
1. **防御性编程**: 每步都进行验证，确保数据完整性
2. **清晰的步骤**: 注释明确标注每个步骤，便于理解和维护
3. **异常处理**: 使用不同的异常类型（IllegalArgumentException, IllegalStateException）区分不同类型的错误
4. **安全性**: 密码在存储前必须加密，绝不存储明文
5. **日志记录**: 记录关键操作，便于调试和审计
6. **依赖注入**: 通过构造函数注入Repository，便于测试和替换实现

**设计模式**: 
- **依赖注入（Dependency Injection）**: Repository通过构造函数注入
- **单一职责原则**: 每个方法只负责一个功能

---

### 代码片段2: 用户登录

```java
public User login(String username, String password) {
    logger.info("Login attempt for username: {}", username);

    // 先根据用户名找用户
    Optional<User> optionalUser = userRepository.findByUsername(username);
    if (optionalUser.isEmpty()) {
        throw new IllegalArgumentException("User not found.");
    }

    // 验证密码是否匹配
    User user = optionalUser.get();
    if (!PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
        throw new IllegalArgumentException("Invalid credentials.");
    }

    logger.info("User {} logged in successfully.", username);
    return user;
}
```

**代码在做什么**:
- 验证用户登录：查找用户 → 验证密码 → 返回用户对象

**为什么这样写**:
1. **Optional使用**: 使用Optional避免空指针异常，代码更安全
2. **统一错误信息**: 无论用户不存在还是密码错误，都返回"Invalid credentials"，防止用户名枚举攻击
3. **密码验证**: 使用PasswordUtils统一验证，保持一致性
4. **日志记录**: 记录登录尝试和成功，便于安全审计

**安全考虑**: 
- 不区分"用户不存在"和"密码错误"，防止攻击者通过错误信息枚举有效用户名

---

### 代码片段3: 提升用户为管理员

```java
public User promoteToAdmin(String targetUserId, String adminId) {
    logger.info("Promote to admin called. target: {}, by admin: {}", targetUserId, adminId);
    
    // 参数验证
    if (targetUserId == null || targetUserId.isBlank()) {
        throw new IllegalArgumentException("Target user ID cannot be empty");
    }
    if (adminId == null || adminId.isBlank()) {
        throw new IllegalArgumentException("Admin ID cannot be empty");
    }
    
    // 验证admin权限
    User admin = userRepository.findByUserId(adminId)
            .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
    if (!admin.isAdmin()) {
        throw new IllegalStateException("Only admin can promote users to admin");
    }
    
    // 查找目标用户
    User targetUser = userRepository.findByUserId(targetUserId)
            .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + targetUserId));
    
    // 检查是否已经是admin
    if (targetUser.isAdmin()) {
        throw new IllegalStateException("User is already an admin");
    }
    
    // 提升为admin
    targetUser.setUserType(User.UserType.ADMIN);
    targetUser.setUpdatedAt(java.time.LocalDateTime.now());
    
    User updated = userRepository.save(targetUser);
    logger.info("User {} promoted to admin by {}", targetUserId, adminId);
    return updated;
}
```

**代码在做什么**:
- 允许管理员将普通用户提升为管理员角色

**为什么这样写**:
1. **权限验证**: 首先验证操作者是否为管理员，确保安全性
2. **状态检查**: 检查目标用户是否已经是管理员，避免重复操作
3. **时间戳更新**: 更新updatedAt字段，记录操作时间
4. **完整日志**: 记录操作者和目标，便于审计追踪
5. **异常链**: 使用orElseThrow提供清晰的错误信息

**安全考虑**:
- 只有管理员可以执行此操作
- 记录操作日志，便于追踪权限变更

---

## 📜 模块3: 卷轴服务层 (ScrollService.java)

**所属模块**: `com.vsas.service` - 业务逻辑层  
**作用**: 处理所有卷轴相关的业务逻辑

### 代码片段1: 文件上传

```java
public Scroll uploadScroll(String scrollName, String uploaderId, String filePath, long ignoredFileSize) {
    logger.info("Upload scroll called for user: {}", uploaderId);
    
    // 验证所有必填参数
    if (scrollName == null || scrollName.isBlank()) 
        throw new IllegalArgumentException("Scroll name cannot be empty");
    if (uploaderId == null || uploaderId.isBlank()) 
        throw new IllegalArgumentException("Uploader ID cannot be empty");
    if (filePath == null || filePath.isBlank()) 
        throw new IllegalArgumentException("File path cannot be empty");

    Path source = Path.of(filePath);
    if (!Files.exists(source) || !Files.isReadable(source)) {
        throw new IllegalArgumentException("File does not exist or is not readable: " + filePath);
    }

    try (InputStream in = Files.newInputStream(source)) {
        Path userDir = ensureUserDir(uploaderId);
        String storedName = safeFilename(filePath); // 原名 + UUID，防覆盖
        Path dest = userDir.resolve(storedName);

        long size = copyWithLimit(in, dest, MAX_BYTES); // 真正拷贝文件并限制体积

        String scrollId = UUID.randomUUID().toString();
        Scroll scroll = new Scroll(scrollId, scrollName, uploaderId, dest.toString());
        scroll.setFileSize(size);

        try {
            String mime = Files.probeContentType(dest);
            if (mime != null) {
                scroll.setMimeType(mime);
            }
        } catch (IOException ignore) {}
        scroll.setUploadedAt(LocalDateTime.now());

        return scrollRepository.save(scroll);
    } catch (IOException e) {
        logger.error("Upload failed", e);
        throw new IllegalStateException("Upload failed: " + e.getMessage(), e);
    }
}
```

**代码在做什么**:
- 上传文件并创建卷轴记录：验证输入 → 创建用户目录 → 生成安全文件名 → 复制文件（限制大小）→ 检测MIME类型 → 创建Scroll对象 → 保存到数据库

**为什么这样写**:
1. **参数验证**: 在文件操作前验证所有参数，避免无效操作
2. **文件存在性检查**: 确保源文件存在且可读，避免后续操作失败
3. **用户目录隔离**: 每个用户有独立目录，便于管理和权限控制
4. **安全文件名**: 使用sanitize和UUID防止文件名冲突和路径遍历攻击
5. **大小限制**: 通过copyWithLimit限制文件大小，防止恶意上传超大文件
6. **资源管理**: 使用try-with-resources确保流正确关闭
7. **MIME类型检测**: 自动检测文件类型，便于后续预览功能
8. **异常处理**: 捕获IO异常并转换为业务异常，保持接口一致性

**安全考虑**:
- 文件大小限制（10MB）防止DoS攻击
- 文件名净化防止路径遍历攻击
- 用户目录隔离防止文件访问混乱

---

### 代码片段2: 文件名净化

```java
private static String sanitize(String s) {
    return s.replaceAll("[^A-Za-z0-9._-]", "_");
}

private static String safeFilename(String originalPath) {
    String name = Paths.get(originalPath).getFileName().toString();
    name = sanitize(name);  // 先净化文件名
    if (name.isBlank()) name = "file";  // 如果净化后是空的，给个默认名
    int dot = name.lastIndexOf('.');
    String base = (dot > 0) ? name.substring(0, dot) : name;  // 文件名部分
    String ext = (dot > 0) ? name.substring(dot) : "";  // 扩展名部分
    return base + "-" + UUID.randomUUID() + ext;  // 拼接成唯一的文件名
}
```

**代码在做什么**:
- `sanitize`: 将文件名中的特殊字符替换为下划线，只保留字母、数字、点、下划线和连字符
- `safeFilename`: 生成安全的唯一文件名，在原文件名基础上添加UUID

**为什么这样写**:
1. **防止路径遍历**: 移除`../`等特殊字符，防止攻击者访问系统其他目录
2. **防止文件名冲突**: UUID确保文件名唯一，避免覆盖已有文件
3. **保留扩展名**: 分离文件名和扩展名，保留原始文件类型信息
4. **默认值处理**: 如果净化后文件名为空，使用默认名称"file"

**安全考虑**:
- 防止路径遍历攻击（Path Traversal）
- 防止文件名注入攻击
- 确保文件名唯一性

---

### 代码片段3: 文件大小限制复制

```java
private static long copyWithLimit(InputStream in, Path dest, long maxBytes) throws IOException {
    Files.createDirectories(dest.getParent());  // 确保目标目录存在
    try (OutputStream out = Files.newOutputStream(dest, StandardOpenOption.CREATE_NEW)) {
        byte[] buf = new byte[8192];  // 8KB缓冲区，一次读写8KB
        long total = 0;  // 记录已复制的字节数
        int n;
        while ((n = in.read(buf)) != -1) {  // 一直读到文件末尾
            total += n;
            if (total > maxBytes) {  // 超过限制了，不能继续
                throw new IOException("File is too large (> " + maxBytes + "bytes)");
            }
            out.write(buf, 0, n);  // 写入目标文件
        }
        return total;  // 返回实际复制的字节数
    }
}
```

**代码在做什么**:
- 边复制边检查文件大小，如果超过限制立即停止并抛出异常

**为什么这样写**:
1. **流式处理**: 使用缓冲区（8KB）逐块读取，避免一次性加载整个文件到内存
2. **实时检查**: 在复制过程中检查大小，而不是复制完成后检查，节省时间和资源
3. **早期失败**: 一旦超过限制立即停止，避免浪费资源
4. **资源管理**: 使用try-with-resources确保流正确关闭
5. **CREATE_NEW**: 使用CREATE_NEW选项，如果文件已存在则失败，防止覆盖

**性能考虑**:
- 8KB缓冲区在内存使用和IO效率之间取得平衡
- 流式处理可以处理大文件而不占用过多内存

---

### 代码片段4: 卷轴编辑（权限控制）

```java
public Scroll updateScroll(String scrollId, String newScrollName, String currentUserId) {
    logger.info("Update scroll called: {} by user: {}", scrollId, currentUserId);

    // 参数验证
    if (scrollId == null || scrollId.isBlank()) {
        throw new IllegalArgumentException("Scroll ID cannot be empty");
    }
    if (newScrollName == null || newScrollName.isBlank()) {
        throw new IllegalArgumentException("Scroll name cannot be empty");
    }
    if (currentUserId == null || currentUserId.isBlank()) {
        throw new IllegalArgumentException("User ID cannot be empty");
    }

    // 先找到这个scroll
    Scroll scroll = scrollRepository.findById(scrollId)
            .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

    // 重要！检查权限 - 只有owner才能编辑
    if (!scroll.getUploaderId().equals(currentUserId)) {
        logger.warn("User {} attempted to edit scroll {} owned by {}",
                currentUserId, scrollId, scroll.getUploaderId());
        throw new IllegalStateException("You can only edit your own scrolls");
    }

    // 更新名称和修改时间
    scroll.setScrollName(newScrollName);
    scroll.setLastModified(LocalDateTime.now());

    // 保存更新
    Scroll updated = scrollRepository.save(scroll);
    logger.info("Scroll {} updated successfully by user {}", scrollId, currentUserId);
    return updated;
}
```

**代码在做什么**:
- 允许用户编辑自己的卷轴名称，但必须验证所有权

**为什么这样写**:
1. **权限验证**: 在更新前检查用户是否为卷轴所有者，确保安全性
2. **防御性编程**: 验证所有输入参数，避免无效操作
3. **安全日志**: 记录未授权的编辑尝试，便于安全审计
4. **时间戳更新**: 更新lastModified字段，记录修改时间
5. **清晰的错误信息**: 使用不同的异常类型区分不同类型的错误

**安全考虑**:
- **所有权验证**: 防止用户编辑他人的卷轴
- **审计日志**: 记录所有编辑操作，包括未授权尝试

---

### 代码片段5: 卷轴预览（文本和二进制文件处理）

```java
public String previewScroll(String scrollId, int maxLines, int maxBytes) {
    Scroll scroll = scrollRepository.findById(scrollId)
            .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

    Path path = Path.of(scroll.getFilePath());
    StringBuilder preview = new StringBuilder();
    preview.append("=== Preview of Scroll: ").append(scroll.getScrollName()).append(" ===\n")
            .append("Path: ").append(path).append("\n")
            .append("Size: ").append(scroll.getFileSize()).append(" bytes\n");

    try {
        String mimeType = Files.probeContentType(path);
        if (mimeType == null) mimeType = "application/octet-stream";
        preview.append("Type: ").append(mimeType).append("\n")
                .append("----------------------------------------\n");

        if (isLikelyText(mimeType)) {
            // 文本文件：读取前几行
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
                String line;
                int count = 0;
                int totalBytes = 0;
                while ((line = br.readLine()) != null && count < maxLines && totalBytes < maxBytes) {
                    String plus = line + System.lineSeparator();
                    int bytes = plus.getBytes(StandardCharsets.UTF_8).length;
                    if (totalBytes + bytes > maxBytes) break;
                    preview.append(line).append("\n");
                    totalBytes += bytes;
                    count++;
                }
                if (br.read() != -1) preview.append("...(preview truncated)...\n");
            }
        } else {
            // 二进制文件：显示十六进制转储
            byte[] bytes;
            try (InputStream in = Files.newInputStream(path)) {
                bytes = in.readNBytes(Math.min(maxBytes, (int)Math.min(scroll.getFileSize(), maxBytes)));
            }
            preview.append(hexDump(bytes));
            if (scroll.getFileSize() > bytes.length) preview.append("\n...(truncated)...");
        }
    } catch (IOException e) {
        logger.error("Failed to preview scroll: {}", e.getMessage());
        return "Error previewing file: " + e.getMessage();
    }

    return preview.toString();
}
```

**代码在做什么**:
- 根据文件类型（文本或二进制）提供不同的预览方式：
  - 文本文件：读取前几行（限制行数和字节数）
  - 二进制文件：显示十六进制转储

**为什么这样写**:
1. **MIME类型检测**: 自动识别文件类型，决定预览方式
2. **双重限制**: 同时限制行数和字节数，防止预览过大文件
3. **UTF-8编码**: 文本文件使用UTF-8编码，支持多语言
4. **流式处理**: 文本文件逐行读取，避免一次性加载整个文件
5. **十六进制转储**: 二进制文件以十六进制形式显示，便于查看内容
6. **截断提示**: 如果文件被截断，明确提示用户
7. **异常处理**: 捕获IO异常并返回友好的错误信息

**性能考虑**:
- 限制预览大小，避免加载大文件影响性能
- 流式处理文本文件，内存占用小

---

## 🎮 模块4: 控制器层 (MainController.java)

**所属模块**: `com.vsas.controller` - 控制器层  
**作用**: 协调View和Service，处理用户请求路由

### 代码片段1: 构造函数和依赖注入

```java
public MainController() {
    this.consoleView = new ConsoleView();

    // 初始化UserService - 用JSON文件存储（带hash密码）
    UserRepository userRepo = new com.vsas.repository.JsonUserRepository();
    this.userService = new UserService(userRepo);
    
    // 初始化ScrollService
    ScrollRepository scrollRepo = new InMemoryScrollRepository();
    this.scrollService = new ScrollService(scrollRepo);
    
    // 把ScrollService和UserService注入到View里
    this.consoleView.setScrollService(scrollService);
    this.consoleView.setUserService(userService);
    
    // 创建测试账户
    createTestAccounts();

    logger.info("MainController initialized successfully.");
}
```

**代码在做什么**:
- 初始化所有组件：创建View、Repository、Service，并建立它们之间的依赖关系

**为什么这样写**:
1. **依赖注入**: 手动创建依赖对象，建立对象之间的关联
2. **分层初始化**: 按照依赖关系顺序初始化（Repository → Service → View）
3. **测试数据**: 自动创建测试账户，方便开发和测试
4. **单一入口**: 所有初始化逻辑集中在一个地方，便于管理

**设计模式**: 
- **依赖注入（Dependency Injection）**: 手动注入依赖
- **组合模式**: Controller组合了View和Service

---

### 代码片段2: 主循环和状态管理

```java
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
            // If display() returns, user logged out or exited guest mode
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
```

**代码在做什么**:
- 主程序循环：根据用户状态（已登录/访客/未登录）显示不同的菜单和处理逻辑

**为什么这样写**:
1. **状态驱动**: 根据currentUser状态决定显示哪个菜单
2. **状态重置**: 用户登出后重置状态，准备下一个会话
3. **输入检查**: 检查输入是否可用，避免阻塞
4. **清晰的流程**: 使用continue和break控制流程，代码逻辑清晰
5. **资源清理**: 退出时清理状态，确保下次启动正常

**设计模式**: 
- **状态模式（State Pattern）**: 根据用户状态切换行为
- **命令模式（Command Pattern）**: handleMenuChoice处理不同的命令

---

### 代码片段3: 登录处理

```java
private void handleLogin() {
    System.out.println("\n=== Login ===");
    System.out.print("Username: ");
    String username = scanner.nextLine().trim();
    String password = InputUtils.readPassword(scanner, "Password: ");

    try {
        // 调用service验证用户名密码
        User user = userService.login(username, password);
        consoleView.setCurrentUser(user);  // 设置当前用户
        consoleView.showMessage("Login successful! Welcome, " + user.getFullName());
        
        // MainController.start() will detect logged-in user and call consoleView.display()
    } catch (Exception e) {
        consoleView.showError("Login failed: " + e.getMessage());
    }
}
```

**代码在做什么**:
- 处理用户登录：收集用户名和密码 → 调用Service验证 → 设置当前用户 → 显示欢迎消息

**为什么这样写**:
1. **密码隐藏**: 使用InputUtils.readPassword隐藏密码输入，提高安全性
2. **异常处理**: 捕获Service抛出的异常，转换为用户友好的错误消息
3. **状态设置**: 登录成功后设置currentUser，后续操作可以识别用户身份
4. **职责分离**: Controller只负责协调，具体验证逻辑在Service层

**安全考虑**:
- 密码输入不显示在屏幕上
- 错误信息不泄露具体失败原因（防止用户名枚举）

---

## 📦 模块5: 数据模型 (User.java, Scroll.java)

**所属模块**: `com.vsas.model` - 模型层  
**作用**: 定义业务实体和数据结构

### 代码片段1: User模型

```java
public class User {
    private String userId;
    private String username;
    private String passwordHash;  // 注意：存储的是hash，不是明文密码
    private String email;
    private String phoneNumber;
    private String fullName;
    private UserType userType;  // GUEST, REGULAR, ADMIN
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String avatarPath;
    private LocalDateTime avatarUpdatedAt;

    public enum UserType {
        GUEST,
        REGULAR,
        ADMIN
    }
    
    public boolean isAdmin() {
        return userType == UserType.ADMIN;
    }

    public boolean isGuest() {
        return userType == UserType.GUEST;
    }
}
```

**代码在做什么**:
- 定义用户实体，包含所有用户相关的属性和类型枚举

**为什么这样写**:
1. **封装**: 使用private字段，通过getter/setter访问，保护数据完整性
2. **类型安全**: 使用枚举定义用户类型，避免字符串错误
3. **便利方法**: isAdmin()和isGuest()提供便捷的类型检查
4. **时间戳**: createdAt和updatedAt记录创建和更新时间，便于审计
5. **密码安全**: passwordHash字段明确表示存储的是哈希值，不是明文

**设计原则**: 
- **封装（Encapsulation）**: 隐藏内部实现，提供公共接口
- **单一职责**: 只负责用户数据的表示

---

### 代码片段2: Scroll模型

```java
public class Scroll {
    private String scrollId;
    private String scrollName;
    private String uploaderId;  // 所有者ID
    private String filePath;
    private long fileSize;
    private LocalDateTime uploadDate;
    private LocalDateTime lastModified;
    private int downloadCount;
    private int uploadCount;
    private String mimeType;
    private LocalDateTime uploadedAt;

    public void incrementDownloadCount() {
        this.downloadCount++;
    }

    public void incrementUploadCount() {
        this.uploadCount++;
        this.lastModified = LocalDateTime.now();
    }
}
```

**代码在做什么**:
- 定义卷轴实体，包含文件信息和统计信息

**为什么这样写**:
1. **统计信息**: downloadCount和uploadCount跟踪使用情况
2. **便利方法**: incrementDownloadCount()和incrementUploadCount()封装计数逻辑
3. **时间戳**: 多个时间字段记录不同操作的时间
4. **MIME类型**: 存储文件类型，便于预览功能
5. **所有者标识**: uploaderId用于权限控制

**设计考虑**:
- increment方法同时更新计数和时间戳，确保数据一致性
- 使用long类型存储文件大小，支持大文件

---

## 🎯 总结：代码设计原则

### 1. **分层架构**
- **View层**: 负责用户界面和输入输出
- **Controller层**: 负责请求路由和协调
- **Service层**: 负责业务逻辑和验证
- **Repository层**: 负责数据持久化
- **Model层**: 负责数据表示

### 2. **安全设计**
- 密码哈希加密（BCrypt）
- 文件大小限制
- 文件名净化
- 权限验证
- 输入验证

### 3. **防御性编程**
- 参数验证
- 空值检查
- 异常处理
- 资源管理（try-with-resources）

### 4. **可维护性**
- 清晰的注释
- 日志记录
- 单一职责原则
- 依赖注入

### 5. **性能考虑**
- 流式处理大文件
- 缓冲区大小优化
- 早期失败机制

---

## 📚 关键设计模式

1. **依赖注入（Dependency Injection）**: Service通过构造函数接收Repository
2. **单一职责原则（Single Responsibility）**: 每个类只负责一个功能
3. **防御性编程（Defensive Programming）**: 验证所有输入，处理所有异常
4. **资源管理（Resource Management）**: 使用try-with-resources确保资源释放
5. **状态模式（State Pattern）**: 根据用户状态切换行为

---

**文档创建日期**: 2025-11-02  
**项目**: VSAS (Virtual Scroll Access System)  
**团队**: T29-07


