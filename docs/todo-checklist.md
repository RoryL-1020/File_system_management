# VSAS 项目待办事项总清单

**最后更新：** 2025-10-29  
**当前 Sprint：** Sprint 3  
**截止日期：** Week 12 Tutorial

---

## 📋 Sprint 2 剩余任务

### 所有成员
- [ ] 完成 Sprint 2 报告
- [ ] Sprint 2 代码打 tag `v2.0`
- [ ] Sprint 2 Demo 准备

### Kaffa
- [ ] 在 View Scrolls 表格中添加下载/上传次数列
- [ ] 更新 `printScrollTableHeader()` 显示统计信息

### Leon  
- [ ] Upload 成功后显示详细信息（Scroll ID, Upload Date, File Size）
- [ ] 添加文件大小限制提示

### Rory
- [ ] 确认 `viewScrolls()` 完整实现（不是 placeholder）
- [ ] 确认 Guest View Scrolls 正常工作

---

## 🔴 Sprint 3 核心任务

### US-004: Admin 功能（Rory）

**UserService.java**
- [ ] `List<User> getAllUsers()`
- [ ] `void deleteUser(String userId, String adminId)`
- [ ] `User createAdminUser(...)`
- [ ] `User createUserByAdmin(...)`
- [ ] `Map<String, Object> getSystemStats()`

**ScrollService.java**
- [ ] `Map<String, Object> getScrollStats(String scrollId)`
- [ ] `List<Map<String, Object>> getAllScrollStats()`

**MainController.java**
- [ ] 在 `createTestAccounts()` 添加 Admin 测试账户
- [ ] 显示 Admin 账户信息

**ConsoleView.java**
- [ ] `showAdminMenu()` - Admin 专用菜单
- [ ] `viewAllUsers()` - 查看所有用户
- [ ] `addUserByAdmin()` - 添加用户
- [ ] `deleteUserByAdmin()` - 删除用户
- [ ] `createAdminAccount()` - 创建 Admin
- [ ] `viewScrollStatistics()` - 查看统计
- [ ] 修改 `showMainMenu()` 检测 Admin

**测试**
- [ ] `UserServiceTest` - Admin 方法测试（5个测试）
- [ ] `ScrollServiceTest` - 统计方法测试（2个测试）

---

### US-009: Download Scrolls（Leon）

**ScrollService.java**
- [ ] `Path downloadScroll(String scrollId, String userId, String targetPath)`
- [ ] 调用 `scroll.incrementDownloadCount()`
- [ ] Guest 权限检查（抛异常）
- [ ] 文件不存在错误处理

**ConsoleView.java**
- [ ] `downloadScroll()` - 下载界面
- [ ] 在 `viewScrolls()` 添加下载选项
- [ ] Guest 隐藏下载选项
- [ ] 显示下载成功消息

**测试**
- [ ] `testDownloadScroll()` - 正常下载
- [ ] `testDownloadScrollIncreasesCount()` - 验证计数
- [ ] `testDownloadScrollAsGuest()` - Guest 应失败
- [ ] `testDownloadScrollNotFound()` - 文件不存在

---

### US-011: Preview Scrolls（Leon）

**ScrollService.java**
- [ ] `byte[] previewScroll(String scrollId, int maxBytes)`
- [ ] `String getScrollMetadata(String scrollId)`
- [ ] 无权限检查（Guest 可用）

**ConsoleView.java**
- [ ] `previewScroll()` - 预览界面
- [ ] 显示元数据
- [ ] 显示文件内容预览
- [ ] 在 `viewScrolls()` 添加预览选项
- [ ] 在 `viewScrollsAsGuest()` 添加预览选项

**测试**
- [ ] `testPreviewScroll()` - 预览功能
- [ ] `testPreviewScrollAsGuest()` - Guest 可预览
- [ ] `testGetScrollMetadata()` - 元数据
- [ ] `testPreviewScrollNotFound()` - 文件不存在

---

### US-012: Update User Profile（Kaffa）

**UserService.java**
- [ ] `User updatePassword(String userId, String oldPwd, String newPwd)`
- [ ] `User updateEmail(String userId, String newEmail)`
- [ ] `User updatePhone(String userId, String newPhone)`
- [ ] `User updateFullName(String userId, String newFullName)`

**ConsoleView.java**
- [ ] 完成 `myProfile()` - 显示当前信息和菜单
- [ ] `updatePassword()` - 修改密码界面
- [ ] `updateEmail()` - 修改邮箱界面
- [ ] `updatePhone()` - 修改电话界面
- [ ] `updateFullName()` - 修改姓名界面

**测试**
- [ ] `testUpdatePassword()` - 密码更新
- [ ] `testUpdatePasswordWrongOld()` - 旧密码错误
- [ ] `testUpdateEmail()` - 邮箱更新
- [ ] `testUpdateEmailInvalid()` - 无效邮箱
- [ ] `testUpdatePhone()` - 电话更新
- [ ] `testUpdateFullName()` - 姓名更新

---

### US-010: Search Filters（Kaffa）

**ScrollRepository.java & InMemoryScrollRepository.java**
- [ ] `List<Scroll> findByScrollNameContaining(String name)`
- [ ] `List<Scroll> findByScrollId(String scrollId)`
- [ ] `List<Scroll> findByUploadDateBetween(LocalDateTime start, LocalDateTime end)`

**ScrollService.java**
- [ ] `List<Scroll> searchScrolls(String name, String scrollId, String uploaderId, LocalDateTime start, LocalDateTime end)`

**ConsoleView.java**
- [ ] `searchScrolls()` - 搜索界面
- [ ] 输入搜索条件
- [ ] 显示搜索结果
- [ ] 在 `viewScrolls()` 添加搜索选项

**测试**
- [ ] `InMemoryScrollRepositoryTest` - 3个搜索方法测试
- [ ] `ScrollServiceTest.testSearchScrolls()` - 组合搜索
- [ ] `ScrollServiceTest.testSearchScrollsWithNullFilters()` - 部分条件

---

## 🧪 测试与质量保证

### 单元测试
- [ ] 所有新功能有单元测试
- [ ] 所有测试通过（`./gradlew test`）
- [ ] 代码覆盖率 > 75%（`./gradlew jacocoTestReport`）

### 集成测试
- [ ] 注册 → 登录 → 上传 → 下载流程
- [ ] Admin 工作流测试
- [ ] Guest 访问限制测试
- [ ] 搜索功能端到端测试

### 代码质量
- [ ] 无 linter 错误
- [ ] 代码有清晰注释
- [ ] 遵循命名规范
- [ ] Git commit message 清晰（使用 US 编号）

---

## 📦 CI/CD 检查

- [ ] Jenkins 自动构建正常
- [ ] JUnit 自动测试运行
- [ ] JaCoCo 覆盖率报告生成
- [ ] GitHub 代码已同步
- [ ] Sprint 2 打 tag `v2.0`
- [ ] Sprint 3 打 tag `v3.0`

---

## 📄 文档更新

### README.md
- [ ] 项目描述
- [ ] 安装说明（Gradle、Java 版本）
- [ ] 运行说明（如何启动程序）
- [ ] 测试说明（如何运行测试）
- [ ] 测试账户信息
  ```
  普通用户: testuser1 / Password123!
  普通用户: testuser2 / SecurePass456#
  Admin: admin / Admin123!
  ```
- [ ] 功能列表
- [ ] 项目结构说明

### Sprint 报告
- [ ] Sprint 2 报告（Due: Week 11 Sunday 11:59pm）
  - Sprint Goal
  - 完成的 User Stories
  - Scrum 活动记录
  - 遇到的问题和解决方案
  - 截图和证据
  
- [ ] Sprint 3 报告（Due: Week 12 Sunday 11:59pm）
  - Sprint Goal
  - 完成的 User Stories
  - 最终产品功能
  - 测试结果
  - 团队贡献表
  - 项目反思

---

## 🎯 Sprint 3 Demo 准备（Week 12 Tutorial）

### 演示准备
- [ ] 每个成员准备自己负责功能的演示（3-5分钟）
- [ ] 准备演示脚本
- [ ] 测试所有功能正常运行
- [ ] 准备回答客户（Tutor）问题

### 演示内容
**Rory 演示：**
- [ ] Admin 登录
- [ ] 查看所有用户
- [ ] 添加新用户
- [ ] 删除用户
- [ ] 查看 Scroll 统计

**Leon 演示：**
- [ ] 下载 Scroll
- [ ] 验证下载计数增加
- [ ] 预览 Scroll（Guest 和登录用户）
- [ ] 显示元数据

**Kaffa 演示：**
- [ ] 更新用户资料（密码、邮箱、电话、姓名）
- [ ] 搜索 Scroll（按名称、ID、日期）
- [ ] 显示搜索结果

### 提交内容
- [ ] 可执行 JAR 文件（`build/libs/vsas-1.0-SNAPSHOT.jar`）
- [ ] 运行说明文档
- [ ] Sprint 3 报告（PDF）
- [ ] 源代码（GitHub 链接）
- [ ] 签名的 Assignment Coversheet

---

## ⏱️ 时间节点

| 日期 | 事项 | 负责人 |
|------|------|--------|
| Week 10 结束 | Sprint 2 任务完成 | 所有人 |
| Week 10 Sunday | Sprint 2 报告提交 | 所有人 |
| Week 11 前半周 | Admin + Download + Update Profile | Rory, Leon, Kaffa |
| Week 11 后半周 | Search + Preview | Leon, Kaffa |
| Week 11 Tutorial | Sprint 2 Demo | 所有人 |
| Week 11 Sunday | Sprint 2 报告提交截止 | 所有人 |
| Week 12 前半周 | 完成所有功能 + 单元测试 | 所有人 |
| Week 12 中期 | 集成测试 + Bug 修复 | 所有人 |
| Week 12 后期 | Demo 准备 + 文档 | 所有人 |
| Week 12 Tutorial | Sprint 3 Demo | 所有人 |
| Week 12 Sunday | Sprint 3 报告提交截止 | 所有人 |
| Week 13 Tutorial | 个人 Oral Quiz | 所有人 |

---

## 🏆 成功标准

**项目完成时应达到：**
- ✅ 所有 5 个 User Stories 完整实现
- ✅ 代码覆盖率 > 75%
- ✅ 所有测试通过
- ✅ CI/CD 正常运行
- ✅ 文档完整（README + Sprint 报告）
- ✅ 可运行的 JAR 文件
- ✅ 成功完成 Demo
- ✅ 每个成员都有可量化的贡献

---

## 📞 问题上报

**遇到阻碍时：**
1. 记录在每日 Stand-up 中
2. 在团队群组讨论
3. 及时向 Tutor 寻求帮助
4. 记录在 Sprint 报告的"问题与解决"部分

**常见问题：**
- 任务完成时间超出预期 → 简化实现或寻求帮助
- 测试覆盖率不足 → 补充边界测试和异常测试
- 功能集成出现冲突 → 代码 review 并协调接口
- Jenkins 构建失败 → 检查依赖和配置

---

**祝开发顺利！🚀**

