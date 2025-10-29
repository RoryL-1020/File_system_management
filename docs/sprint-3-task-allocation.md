# Sprint 2 & 3 任务分配与待办清单

**项目：** Virtual Scroll Access System (VSAS)  
**团队：** 3人小组  
**时间：** Sprint 2 剩余 + Sprint 3 (Week 10-12)  
**目标：** 完成所有必需功能，准备最终演示

---

## 📊 项目进度总览

### ✅ 已完成功能（Sprint 1 & 2）
- ✅ US-001: 用户注册
- ✅ US-002: 用户登录  
- ✅ US-003: Guest 访问模式
- ✅ US-005: Upload Scroll 功能
- ✅ US-006: Edit Scroll 功能（Kaffa）
- ✅ US-007: Delete Scroll 功能（Kaffa）
- ✅ US-008: View Scrolls 基础功能（Rory）
- ✅ 密码加密存储
- ✅ Repository & Service 层架构

### 🔴 待完成功能（Sprint 2 剩余 + Sprint 3）
- ⏳ US-004: Admin 功能 → **Rory**
- ⏳ US-009: Download Scrolls → **Leon**
- ⏳ US-010: Search Filters → **Kaffa**
- ⏳ US-011: Preview Scrolls → **Leon**
- ⏳ US-012: Update User Profile → **Kaffa**
- ⏳ 完善 View Scrolls 显示统计信息 → **Kaffa**
- ⏳ 优化 Upload Scroll 显示 → **Leon**

---

## 👥 成员任务分配

### 🧑‍💻 成员 1: Kaffa

**已完成：** US-006 (Edit Scroll), US-007 (Delete Scroll)

#### Sprint 2 剩余任务
- [ ] **Task 1.1: 完善 View Scrolls 界面显示**
  - 在 `ConsoleView.viewScrolls()` 表格中添加 "Downloads" 和 "Uploads" 列
  - 在 `ConsoleView.viewScrollsAsGuest()` 中同步修改
  - 更新 `printScrollTableHeader()` 方法
  - 优化表格显示格式

#### Sprint 3 任务

**US-012: 更新用户资料（Update User Profile）**

Service 层 (`UserService.java`):
- [ ] `User updatePassword(String userId, String oldPassword, String newPassword)`
  - 验证旧密码正确性
  - 加密新密码
  - 更新 updatedAt 时间戳
- [ ] `User updateEmail(String userId, String newEmail)`
  - 验证 email 格式
  - 检查 email 是否已被使用
- [ ] `User updatePhone(String userId, String newPhone)`
  - 验证电话格式
- [ ] `User updateFullName(String userId, String newFullName)`

View 层 (`ConsoleView.java`):
- [ ] 完成 `myProfile()` 方法（第341行现在是 placeholder）
  - 显示当前用户所有信息
  - 提供更新选项菜单（1.修改密码 2.修改邮箱 3.修改电话 4.修改姓名）
- [ ] `updatePassword()` - 修改密码界面
  - 输入旧密码
  - 输入新密码（两次确认）
- [ ] `updateEmail()` - 修改邮箱界面
- [ ] `updatePhone()` - 修改电话界面
- [ ] `updateFullName()` - 修改姓名界面

测试 (`UserServiceTest.java`):
- [ ] `testUpdatePassword()` - 测试密码更新
- [ ] `testUpdatePasswordWithWrongOldPassword()` - 测试旧密码错误
- [ ] `testUpdateEmail()` - 测试邮箱更新
- [ ] `testUpdateEmailInvalidFormat()` - 测试无效邮箱格式
- [ ] `testUpdatePhone()` - 测试电话更新
- [ ] `testUpdateFullName()` - 测试姓名更新

**US-010: 搜索过滤功能（Search Filters）**

Repository 层 (`ScrollRepository.java` & `InMemoryScrollRepository.java`):
- [ ] `List<Scroll> findByScrollNameContaining(String name)` - 按名称模糊搜索
- [ ] `List<Scroll> findByScrollId(String scrollId)` - 按 ID 精确搜索
- [ ] `List<Scroll> findByUploadDateBetween(LocalDateTime start, LocalDateTime end)` - 按日期范围搜索

Service 层 (`ScrollService.java`):
- [ ] `List<Scroll> searchScrolls(String name, String scrollId, String uploaderId, LocalDateTime startDate, LocalDateTime endDate)`
  - 组合多个搜索条件
  - null 参数表示不过滤该字段
  - 返回符合所有条件的 scrolls

View 层 (`ConsoleView.java`):
- [ ] `searchScrolls()` - 搜索界面
  - 输入搜索条件（可选）
  - 显示搜索结果
  - 提供"清除过滤"选项
- [ ] 在 `viewScrolls()` 中添加 "Search/Filter" 选项

测试:
- [ ] `InMemoryScrollRepositoryTest.testFindByScrollNameContaining()`
- [ ] `InMemoryScrollRepositoryTest.testFindByScrollId()`
- [ ] `InMemoryScrollRepositoryTest.testFindByUploadDateBetween()`
- [ ] `ScrollServiceTest.testSearchScrolls()` - 测试组合搜索
- [ ] `ScrollServiceTest.testSearchScrollsWithNullFilters()` - 测试部分条件

**预计工作量：** 15-18 小时

---

### 🧑‍💻 成员 2: Leon

**已完成：** US-005 (Upload Scroll)

#### Sprint 2 剩余任务
- [ ] **Task 2.1: 优化 Upload Scroll 功能**
  - 修改 `ConsoleView.uploadScroll()` - 成功后显示详细信息
  - 显示：Scroll ID, Upload Date, File Size, File Path
  - 添加文件大小限制提示（当前最大 10MB）
  - 显示上传统计信息

#### Sprint 3 任务

**US-009: 下载功能（Download Scrolls）**

Service 层 (`ScrollService.java`):
- [ ] `Path downloadScroll(String scrollId, String userId, String targetPath)`
  - 读取 scroll 的 filePath
  - 复制文件到用户指定的 targetPath
  - 调用 `scroll.incrementDownloadCount()` 增加下载计数
  - 保存更新后的 scroll
  - 返回下载文件的 Path
- [ ] 权限检查：Guest 用户不能下载（抛出 IllegalStateException）
- [ ] 文件不存在时的错误处理

View 层 (`ConsoleView.java`):
- [ ] `downloadScroll()` - 下载界面
  - 显示所有可下载的 scrolls
  - 让用户选择要下载的 scroll
  - 输入保存路径（或使用默认路径如 `./downloads/`）
  - 显示下载进度/成功消息
- [ ] 在 `viewScrolls()` 中添加下载选项
- [ ] 确保 Guest 用户看不到下载选项

测试 (`ScrollServiceTest.java`):
- [ ] `testDownloadScroll()` - 测试正常下载
- [ ] `testDownloadScrollIncreasesCount()` - 验证计数增加
- [ ] `testDownloadScrollAsGuest()` - Guest 下载应抛异常
- [ ] `testDownloadScrollNotFound()` - Scroll 不存在时

**US-011: 预览功能（Preview Scrolls）**

Service 层 (`ScrollService.java`):
- [ ] `byte[] previewScroll(String scrollId, int maxBytes)`
  - 读取文件前 N 字节（默认 1024 字节）
  - 返回字节数组
  - 文件不存在时返回空或抛异常
- [ ] `String getScrollMetadata(String scrollId)`
  - 返回格式化的元数据字符串
  - 包含：Scroll Name, ID, Uploader, Upload Date, File Size, Downloads
- [ ] **不需要**权限检查（Guest 可以预览）

View 层 (`ConsoleView.java`):
- [ ] `previewScroll()` - 预览界面
  - 显示元数据
  - 显示文件内容预览（前几行或十六进制）
  - 提供"下载完整文件"选项（仅登录用户）
- [ ] 在 `viewScrolls()` 中添加预览选项
- [ ] 在 `viewScrollsAsGuest()` 中添加预览选项
- [ ] 格式化显示二进制内容（可以显示为十六进制或尝试解析为文本）

测试 (`ScrollServiceTest.java`):
- [ ] `testPreviewScroll()` - 测试预览功能
- [ ] `testPreviewScrollAsGuest()` - Guest 可以预览
- [ ] `testGetScrollMetadata()` - 测试元数据获取
- [ ] `testPreviewScrollNotFound()` - Scroll 不存在时

**预计工作量：** 15-18 小时

---

### 🧑‍💻 成员 3: Rory

**已完成：** US-008 (View Scrolls 基础功能)

#### Sprint 2 剩余任务
- [ ] **Task 3.1: 确认 View Scrolls 完整实现**
  - 确保 `ConsoleView.viewScrolls()` 完整实现（不是 placeholder）
  - 确保 `ConsoleView.viewScrollsAsGuest()` 正常工作
  - 标记用户自己的 scrolls（显示 "(mine)" 标记）

#### Sprint 3 任务

**US-004: Admin 功能（Admin Management）** - 最大任务

**UserService 层 (`UserService.java`):**
- [ ] `List<User> getAllUsers()`
  - 返回所有注册用户列表
- [ ] `void deleteUser(String userId, String adminId)`
  - 验证 adminId 对应的用户是 Admin
  - 如果不是 Admin，抛出 IllegalStateException
  - 不能删除自己
  - 删除成功返回 true
- [ ] `User createAdminUser(String username, String password, String email, String phone, String fullName, String userId)`
  - 创建新的 Admin 账户
  - 设置 userType 为 ADMIN
  - 只有 Admin 才能调用（需要传入当前 adminId 验证）
- [ ] `User createUserByAdmin(String username, String password, ..., String adminId)`
  - Admin 为其他人创建普通用户账户
- [ ] `Map<String, Object> getSystemStats()`
  - 返回系统统计信息
  - 包含：总用户数、总 Scroll 数、总下载次数等

**ScrollService 层 (`ScrollService.java`):**
- [ ] `Map<String, Object> getScrollStats(String scrollId)`
  - 返回单个 scroll 的统计信息
  - 包含：scrollId, scrollName, uploaderId, uploadCount, downloadCount, fileSize, uploadDate, lastModified
- [ ] `List<Map<String, Object>> getAllScrollStats()`
  - 返回所有 scroll 的统计信息列表
  - 每个 scroll 的统计用 Map 表示

**MainController 层 (`MainController.java`):**
- [ ] 在 `createTestAccounts()` 中添加 Admin 测试账户
  ```java
  User admin = userService.register("admin", "Admin123!", 
      "admin@vsas.com", "0400000000", "System Administrator", "admin-001");
  // 需要在 UserService 中添加方法将用户升级为 admin
  // 或者直接创建时设置
  ```
- [ ] 在控制台输出 Admin 账户信息，方便测试

**ConsoleView 层 (`ConsoleView.java`):**
- [ ] `showAdminMenu()` - Admin 专用主菜单
  - 检查 `currentUser.isAdmin()`
  - 菜单选项：
    1. View All Users
    2. Add User
    3. Delete User
    4. Create Admin Account
    5. View Scroll Statistics
    6. View Scrolls (普通功能)
    7. My Profile
    8. Logout
    9. Exit
- [ ] 修改 `showMainMenu()` 
  - 如果 `currentUser.isAdmin()` 调用 `showAdminMenu()`
  - 否则显示普通菜单
- [ ] `viewAllUsers()` - 查看所有用户
  - 以表格形式显示所有用户
  - 列：Username, Full Name, Email, Phone, User Type, Created At
- [ ] `addUserByAdmin()` - Admin 添加新用户
  - 输入用户信息
  - 选择用户类型（REGULAR/ADMIN）
  - 调用 UserService 创建用户
- [ ] `deleteUserByAdmin()` - Admin 删除用户
  - 显示所有用户列表
  - 输入要删除的用户 ID 或 username
  - 确认删除操作
  - 调用 UserService 删除
- [ ] `createAdminAccount()` - Admin 创建新的 Admin 账户
  - 输入新 admin 的信息
  - 调用 UserService.createAdminUser()
- [ ] `viewScrollStatistics()` - 查看所有 Scroll 统计
  - 以表格形式显示
  - 列：Scroll ID, Scroll Name, Uploader, Uploads, Downloads, File Size, Upload Date
  - 按下载次数排序（可选）

**测试部分:**
- [ ] `UserServiceTest.testGetAllUsers()` - 测试获取所有用户
- [ ] `UserServiceTest.testDeleteUser()` - 测试删除用户
- [ ] `UserServiceTest.testDeleteUserByNonAdmin()` - 非 Admin 删除应失败
- [ ] `UserServiceTest.testDeleteSelf()` - 不能删除自己
- [ ] `UserServiceTest.testCreateAdminUser()` - 测试创建 Admin
- [ ] `UserServiceTest.testCreateAdminUserByNonAdmin()` - 非 Admin 创建应失败
- [ ] `ScrollServiceTest.testGetScrollStats()` - 测试单个 scroll 统计
- [ ] `ScrollServiceTest.testGetAllScrollStats()` - 测试所有 scroll 统计

**预计工作量：** 16-20 小时

---

## 🗓️ Sprint 3 时间规划（Week 11-12）

### Week 11 - Sprint 3 开始

#### Day 1-2（周一-周二）
**所有人：** 
- 完成 Sprint 2 剩余任务
- Sprint 2 代码 review

**Rory:**
- 在 MainController 创建 Admin 测试账户
- 开始 UserService 的 Admin 方法（getAllUsers, deleteUser）

**Leon:**
- 开始 Download 功能的 Service 层实现

**Kaffa:**
- 开始 Update Profile 的 Service 层实现

#### Day 3-4（周三-周四）
**Rory:**
- 完成 UserService Admin 方法
- 开始 AdminMenu UI 和用户管理界面

**Leon:**
- 完成 Download Service 层
- 开始 Download UI 和集成到 View Scrolls

**Kaffa:**
- 完成 Update Profile Service 层
- 开始 Update Profile UI

#### Day 5-7（周五-周日）
**Rory:**
- 完成 Admin 用户管理界面
- 开始 ScrollService 统计功能
- 开始 Admin 统计界面

**Leon:**
- 完成 Download 功能
- 开始 Preview 功能 Service 层

**Kaffa:**
- 完成 Update Profile 功能
- 开始 Search Filter Repository 层

### Week 12 - Sprint 3 冲刺

#### Day 1-3（周一-周三）
**所有人：**
- 完成各自的 User Stories
- 编写单元测试
- 代码覆盖率检查

**Rory:**
- 完成所有 Admin 功能和测试

**Leon:**
- 完成 Preview 功能和测试

**Kaffa:**
- 完成 Search 功能和测试

#### Day 4-5（周四-周五）
**所有人：**
- 集成测试
- 修复 Bug
- 确保代码覆盖率 > 75%
- 更新 README.md
- 确认 CI/CD 正常运行

#### Day 6-7（周六-周日）
**所有人：**
- 准备 Sprint 3 Demo
- 完成 Sprint 3 报告
- 打 Git tag (v3.0)
- 生成可执行 JAR 文件
- 准备演示脚本

---

## ✅ 验收标准

### 每个 User Story 完成时需要确保：

1. **功能完整性**
   - ✅ Service 层业务逻辑完整
   - ✅ View 层用户界面友好
   - ✅ 所有边界情况处理（null、空值、权限等）
   - ✅ 错误处理和用户提示

2. **代码质量**
   - ✅ 代码有清晰的注释（中文或英文）
   - ✅ 遵循项目的命名规范
   - ✅ 没有 linter 错误
   - ✅ 代码已提交到 Git，commit message 清晰

3. **测试覆盖**
   - ✅ 每个 Service 方法有对应的单元测试
   - ✅ 测试覆盖正常流程和异常流程
   - ✅ 所有测试通过
   - ✅ 代码覆盖率 > 75%

4. **集成验证**
   - ✅ 功能在实际运行中正常工作
   - ✅ 与其他模块集成无问题
   - ✅ 能够独立演示该功能

5. **文档**
   - ✅ Git commit 使用 US 编号（如 "US-012: Implement update password"）
   - ✅ 在 Sprint 报告中记录开发过程
   - ✅ 更新相关文档（如有必要）

---

## 📊 工作量统计

| 成员 | User Stories | 任务数 | 预计工时 | 复杂度 |
|------|--------------|--------|----------|--------|
| **Kaffa** | US-012, US-010 | ~25 | 15-18h | 中 |
| **Leon** | US-009, US-011 | ~22 | 15-18h | 中 |
| **Rory** | US-004 | ~30 | 16-20h | 高 |
| **总计** | 5个US | ~77 | 46-56h | - |

**平均每人工时：** 15-19 小时  
**Sprint 3 持续时间：** 2 周（14 天）  
**每天工作量：** 约 1-1.5 小时/天

---

## 🔗 任务依赖关系

```
Sprint 2 完成
    ↓
┌──────────────────────────────────────┐
│      Sprint 3 并行开发               │
│                                      │
│  Kaffa          Leon          Rory  │
│  ↓              ↓              ↓     │
│ US-012        US-009        US-004  │
│ US-010        US-011                │
│  ↓              ↓              ↓     │
│  单元测试      单元测试       单元测试 │
└──────────────────────────────────────┘
    ↓
集成测试 & Bug 修复
    ↓
代码覆盖率验证 (>75%)
    ↓
Sprint 3 Demo 准备
    ↓
最终提交 & 演示
```

**注意：** 所有任务相互独立，可以并行开发，减少团队阻塞。

---

## 📝 每日 Stand-up 检查清单

**每次 Stand-up 需要回答：**
1. 昨天完成了什么？（具体到任务清单的哪几项）
2. 今天计划做什么？（具体到任务清单的哪几项）
3. 有什么阻碍吗？（需要其他成员帮助吗？）

**建议频率：** 至少每周 2 次（周二、周五）

---

## 🎯 最终交付清单

**Week 12 Tutorial 前需要准备：**
- [ ] 所有功能完整实现并测试通过
- [ ] 代码覆盖率报告显示 > 75%
- [ ] Git 已打 tag `v3.0`
- [ ] 可执行 JAR 文件已生成（在 `build/libs/` 目录）
- [ ] README.md 更新（包含 Admin 测试账户信息）
- [ ] Sprint 3 报告完成
- [ ] 每个成员准备好演示自己的功能（3-5 分钟）
- [ ] 团队贡献表更新

**测试账户信息（写入 README.md）：**
- 普通用户 1: `testuser1` / `Password123!`
- 普通用户 2: `testuser2` / `SecurePass456#`
- Admin 账户: `admin` / `Admin123!`

---

## 📞 联系与协作

**遇到问题时：**
1. 先查看项目文档和代码注释
2. 在团队群组提问
3. 安排临时会议讨论
4. 记录在 Sprint 报告中

**代码冲突处理：**
1. 每天至少 pull 一次最新代码
2. 小步提交，频繁 push
3. 遇到冲突及时沟通解决

---

**最后更新：** 2025-10-29  
**状态：** Sprint 3 进行中  
**下次评审：** Week 12 Tutorial

