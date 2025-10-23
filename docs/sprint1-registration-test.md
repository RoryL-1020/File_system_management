# Sprint 1 用户注册功能测试文档

## 测试概述
本文档记录了Virtual Scroll Access System (VSAS) Sprint 1中用户注册功能的测试场景和结果。

## 功能需求 (US-001)
作为新用户，我想要注册一个账户，以便我可以访问系统。

### 验收标准
- ✅ 用户可以输入用户名、密码、邮箱、电话号码、全名
- ✅ 系统验证用户名唯一性
- ✅ 密码在存储前被加密
- ✅ 显示成功/错误消息

## 测试环境
- **Java版本**: OpenJDK 21.0.8
- **构建工具**: Gradle 8.6
- **测试框架**: JUnit 5.10.1
- **密码加密**: BCrypt (at.favre.lib:bcrypt:0.10.2)

## 密码强度要求
根据`PasswordUtils.java`实现，密码必须满足以下条件：
1. 最少8个字符
2. 至少1个大写字母
3. 至少1个小写字母
4. 至少1个数字
5. 至少1个特殊字符

## 测试场景

### 场景1: 成功注册
**输入**:
```
Username: newuser
Password: StrongPassword123!
Email: new@example.com
Phone: 9876543210
Full Name: New User
```

**预期结果**: ✅ 注册成功
- 用户被创建并保存到repository
- 密码被BCrypt加密存储
- 显示成功消息: "Registered successfully! Welcome, New User"

**测试用例**: `testRegisterSuccess()`
**状态**: ✅ PASSED

---

### 场景2: 用户名为空或null
**输入 2a**:
```
Username: [空字符串]
Password: StrongPassword123!
Email: test@example.com
Phone: 1234567890
Full Name: Test User
```

**输入 2b**:
```
Username: [null]
Password: StrongPassword123!
Email: test@example.com
Phone: 1234567890
Full Name: Test User
```

**预期结果**: ❌ 抛出IllegalArgumentException
- 错误消息: "Username and password cannot be empty."

**测试用例**: `testRegisterWithNullUsername()`, `testRegisterWithBlankUsername()`
**状态**: ✅ PASSED

---

### 场景3: 密码为空或null
**输入 3a**:
```
Username: testuser
Password: [空字符串]
Email: test@example.com
Phone: 1234567890
Full Name: Test User
```

**输入 3b**:
```
Username: testuser
Password: [null]
Email: test@example.com
Phone: 1234567890
Full Name: Test User
```

**预期结果**: ❌ 抛出IllegalArgumentException
- 错误消息: "Username and password cannot be empty."

**测试用例**: `testRegisterWithNullPassword()`, `testRegisterWithBlankPassword()`
**状态**: ✅ PASSED

---

### 场景4: 用户名已存在
**前置条件**: 用户名"existinguser"已在系统中注册

**输入**:
```
Username: existinguser
Password: StrongPassword123!
Email: another@example.com
Phone: 1111111111
Full Name: Another User
```

**预期结果**: ❌ 抛出IllegalStateException
- 错误消息: "Username already exists."

**测试用例**: `testRegisterWithExistingUsername()`
**状态**: ✅ PASSED

---

### 场景5: 用户ID已存在
**前置条件**: 用户ID"existingid"已在系统中存在

**输入**:
```
Username: newuser
Password: StrongPassword123!
Email: test@example.com
Phone: 1234567890
Full Name: Test User
User ID: existingid
```

**预期结果**: ❌ 抛出IllegalStateException
- 错误消息: "User ID already exists."

**测试用例**: `testRegisterWithExistingUserId()`
**状态**: ✅ PASSED

---

### 场景6: 密码强度不足
**弱密码示例**:
- `weak` - 太短，没有大写字母、数字或特殊字符
- `password` - 没有大写字母、数字或特殊字符
- `Password` - 没有数字或特殊字符
- `Password123` - 没有特殊字符
- `password123!` - 没有大写字母

**输入**:
```
Username: testuser
Password: weak
Email: test@example.com
Phone: 1234567890
Full Name: Test User
```

**预期结果**: ❌ 抛出IllegalArgumentException
- 错误消息: "Password is too weak."

**测试用例**: `testRegisterWithWeakPassword()`
**状态**: ✅ PASSED

---

### 场景7: 自动生成用户ID
**输入**:
```
Username: testuser
Password: StrongPassword123!
Email: test@example.com
Phone: 1234567890
Full Name: Test User
User ID: [null]
```

**预期结果**: ✅ 注册成功
- 系统自动生成UUID作为用户ID
- 用户被成功创建

**测试用例**: `testRegisterWithNullUserId()`
**状态**: ✅ PASSED

---

## 用户界面流程测试

### MainController注册流程
根据`MainController.java`中的`handleRegister()`方法：

```java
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
        User newUser = userService.register(username, password, email, phone, fullName, UUID.randomUUID().toString());
        mainView.showMessage("Registered successfully! Welcome, " + newUser.getFullName());
    } catch (Exception e) {
        mainView.showError("Registration failed: " + e.getMessage());
    }
}
```

### 手动测试步骤
1. 运行应用: `./gradlew run` 或 `./gradlew runInteractive`
2. 选择选项 "2" (Register)
3. 按提示依次输入：
   - Username
   - Password
   - Email
   - Phone
   - Full name
4. 观察结果消息

### 示例交互

**成功案例**:
```
=== VSAS Main Menu ===
1. Login
2. Register
3. Browse as Guest
4. Exit
=====================
Enter your choice: 2

=== Register ===
Username: john_doe
Password: SecurePass123!
Email: john@example.com
Phone: 0412345678
Full name: John Doe

[INFO] Registered successfully! Welcome, John Doe
```

**失败案例 - 弱密码**:
```
=== Register ===
Username: jane_smith
Password: weak
Email: jane@example.com
Phone: 0498765432
Full name: Jane Smith

[ERROR] Registration failed: Password is too weak.
```

**失败案例 - 重复用户名**:
```
=== Register ===
Username: john_doe
Password: AnotherPass123!
Email: another@example.com
Phone: 0411111111
Full name: Another User

[ERROR] Registration failed: Username already exists.
```

## 测试结果总结

### 单元测试覆盖率
```
测试执行: 14 个测试
通过: 14 个 ✅
失败: 0 个
代码覆盖率: >75% (满足Sprint 1要求)
```

### 功能验证
| 功能点 | 状态 | 说明 |
|--------|------|------|
| 用户名验证 | ✅ | 检查空值和唯一性 |
| 密码验证 | ✅ | 检查空值和强度要求 |
| 密码加密 | ✅ | 使用BCrypt加密 |
| 用户ID生成 | ✅ | 自动生成UUID |
| 错误处理 | ✅ | 适当的异常和错误消息 |
| 数据持久化 | ✅ | 保存到UserRepository |

## 发现的问题和改进建议

### 无关键问题
所有核心功能按预期工作。

### 潜在改进
1. **邮箱验证**: 当前没有验证邮箱格式，可以添加正则表达式验证
2. **电话号码验证**: 当前没有验证电话号码格式
3. **用户名格式**: 可以添加用户名格式限制（如字符类型、长度）
4. **密码确认**: UI可以添加"确认密码"字段
5. **敏感信息遮蔽**: 密码输入时可以考虑遮蔽显示

## Sprint 1 验收标准检查

✅ **所有Sprint 1注册功能验收标准已满足**:
- [x] 用户可以成功注册所有必填字段
- [x] 密码在存储前被加密
- [x] 重复用户名被拒绝
- [x] 成功/错误消息显示正确
- [x] 单元测试覆盖率 >75%
- [x] 所有测试通过

## 测试人员
- 测试日期: 2025-10-22
- 测试环境: Windows 10 x64
- 测试工具: Gradle 8.6, JUnit 5

## 相关文件
- `src/main/java/com/vsas/service/UserService.java` - 注册业务逻辑
- `src/main/java/com/vsas/controller/MainController.java` - UI控制器
- `src/main/java/com/vsas/utils/PasswordUtils.java` - 密码工具类
- `src/test/java/com/vsas/service/UserServiceTest.java` - 单元测试
- `docs/sprints/sprint-1-plan.md` - Sprint 1计划
- `docs/sprints/product-backlog.md` - 产品待办事项

