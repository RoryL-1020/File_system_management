# VSAS Sprint 2 手动测试流程

## 测试环境准备

### 系统要求
- Java 21+
- Gradle 8.6+
- Windows/Mac/Linux命令行

### 启动应用
```bash
cd A2-T29-07

# 方法1: 使用Gradle run
./gradlew run

# 方法2: 使用runInteractive（推荐）
./gradlew runInteractive

# 方法3: 使用JAR
./gradlew jar
java -jar build/libs/vsas-1.0-SNAPSHOT.jar
```

---

## 预置测试账户

系统启动时会自动创建以下测试账户：

### 测试用户1
```
用户名: testuser1
密码: Password123!
邮箱: testuser1@vsas.com
电话: 0412345678
姓名: Test User One
已有滚动条: 2个
  - Ancient Wisdom Scroll
  - Secret Techniques Manual
```

### 测试用户2
```
用户名: testuser2
密码: SecurePass456#
邮箱: testuser2@vsas.com
电话: 0498765432
姓名: Test User Two
已有滚动条: 1个
  - Dragon Scroll
```

---

## 测试场景

## 场景1: 用户登录和查看我的滚动条

### 步骤：
1. 启动应用程序
2. 看到欢迎信息和预置账户信息
3. 选择 `1. Login`
4. 输入测试账户信息：
   ```
   Username: testuser1
   Password: Password123!
   ```
5. 登录成功后，选择 `3. My Scrolls`

### 预期结果：
```
=== My Scrolls ===

Your Scrolls:
─────────────────────────────────────────────────────────────────
1. Ancient Wisdom Scroll
   ID: [UUID]
   Uploaded: 2025-10-22 19:30
   Last Modified: 2025-10-22 19:30
   Downloads: 0
─────────────────────────────────────────────────────────────────
2. Secret Techniques Manual
   ID: [UUID]
   Uploaded: 2025-10-22 19:30
   Last Modified: 2025-10-22 19:30
   Downloads: 0
─────────────────────────────────────────────────────────────────

Options:
1. Edit a scroll
2. Delete a scroll
3. Return to main menu
Select option:
```

✅ **通过标准**: 
- 能看到用户的2个滚动条
- 显示完整信息（名称、ID、时间、下载数）
- 显示编辑和删除选项

---

## 场景2: 编辑自己的滚动条

### 步骤：
1. 在"My Scrolls"页面
2. 选择 `1. Edit a scroll`
3. 输入滚动条编号：`1`
4. 输入新名称：`Ancient Wisdom Scroll - Updated`

### 预期结果：
```
Enter scroll number to edit (or 0 to cancel): 1

=== Edit Scroll ===
Current name: Ancient Wisdom Scroll
Enter new name (or press Enter to keep current): Ancient Wisdom Scroll - Updated

[INFO] Scroll updated successfully!
```

### 验证：
- 再次查看"My Scrolls"，应该看到名称已更新
- 最后修改时间已更新

✅ **通过标准**: 
- 滚动条名称成功更新
- 显示成功消息
- 修改时间已更新

---

## 场景3: 取消编辑操作

### 步骤：
1. 在"My Scrolls"页面
2. 选择 `1. Edit a scroll`
3. 输入滚动条编号：`0`（取消）

### 预期结果：
```
Enter scroll number to edit (or 0 to cancel): 0
```
直接返回My Scrolls页面

✅ **通过标准**: 
- 操作被取消
- 没有任何修改
- 返回上一级菜单
