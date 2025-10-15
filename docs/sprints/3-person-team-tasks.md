# 3人团队任务分配说明

## 团队成员与Sprint 1任务

### 1. Product Owner (zfan0830) - ✅ 已完成
**Sprint 1任务**: 基础UI框架 + 访客功能 (US-003)

**已完成内容**:
- ✅ ConsoleView实现（控制台UI）
- ✅ 主菜单导航系统
- ✅ 访客浏览功能
- ✅ 用户状态显示
- ✅ 视图切换逻辑
- ✅ 单元测试（ConsoleViewTest）

**文件已创建**:
- `src/main/java/com/vsas/view/ConsoleView.java`
- `src/test/java/com/vsas/view/ConsoleViewTest.java`
- 更新了 `MainController.java`

---

### 2. Scrum Master - 🔄 待完成
**Sprint 1任务**: 用户注册功能 (US-001)

**需要完成**:
1. **实现注册功能**
   - 编辑 `src/main/java/com/vsas/service/UserService.java` 中的 `register()` 方法
   - 创建注册表单UI（在ConsoleView中添加具体实现）
   - 验证用户输入（邮箱格式、手机号、用户名唯一性）
   - 使用PasswordUtils加密密码

2. **创建内存存储实现**（如果Developer还未完成数据库）
   ```java
   // 示例：创建 src/main/java/com/vsas/repository/InMemoryUserRepository.java
   public class InMemoryUserRepository implements UserRepository {
       private Map<String, User> users = new HashMap<>();
       // 实现所有接口方法
   }
   ```

3. **编写测试**
   - 创建 `src/test/java/com/vsas/service/UserServiceTest.java`
   - 测试注册的各种场景
   - 确保代码覆盖率>75%

4. **Scrum Master职责**
   - 设置Jira/Trello看板
   - 组织每周2次站会
   - 帮助团队解决阻碍

**分支**: `feature/US-001-user-registration`

---

### 3. Developer - 🔄 待完成
**Sprint 1任务**: 用户登录功能 (US-002) + 数据库设置 + CI/CD

**需要完成**:

1. **数据库设置**
   - 选择数据库（推荐H2内存数据库用于开发）
   - 实现 `UserRepository` 接口
   - 创建数据库连接配置
   - 运行 `src/main/resources/schema.sql`

2. **实现登录功能**
   - 编辑 `src/main/java/com/vsas/service/UserService.java` 中的 `login()` 方法
   - 创建登录表单UI
   - 实现会话管理
   - 密码验证逻辑

3. **CI/CD设置**
   - 在本地或云端配置Jenkins
   - 确保pipeline正常运行
   - 添加缺失的 `gradle-wrapper.jar`
   - 测试自动构建和测试

4. **编写测试**
   - 登录功能的单元测试
   - 数据库操作的集成测试
   - 代码覆盖率>75%

**分支**: `feature/US-002-user-login`

---

## Git工作流程

### 1. 创建功能分支
```bash
git checkout -b feature/your-feature-name
```

### 2. 日常开发流程
```bash
# 拉取最新代码
git pull origin main

# 添加更改
git add .

# 提交（使用英文消息）
git commit -m "Add user registration validation"

# 推送到远程
git push origin feature/your-feature-name
```

### 3. 创建Pull Request
- 在GitHub上创建PR
- 请其他成员review
- 所有测试通过后合并

---

## 重要文件说明

### 已存在的核心文件
- `build.gradle` - 构建配置，已包含所有依赖
- `Jenkinsfile` - CI/CD管道配置
- `src/main/java/com/vsas/utils/PasswordUtils.java` - 密码加密工具
- `src/main/java/com/vsas/model/User.java` - 用户模型
- `src/main/java/com/vsas/model/Scroll.java` - 卷轴模型

### 需要实现的文件
- Scrum Master: 完善UserService的register方法
- Developer: 实现UserRepository和login方法

---

## 测试要求

### 运行测试
```bash
# Windows
gradlew.bat test

# Mac/Linux
./gradlew test
```

### 查看覆盖率报告
```bash
gradlew jacocoTestReport
```
报告位置: `build/reports/jacoco/test/html/index.html`

---

## Sprint 1 Demo准备（Week 10）

每个成员需要演示:
1. **Product Owner**: 展示UI框架和访客功能
2. **Scrum Master**: 展示用户注册流程
3. **Developer**: 展示登录功能和CI/CD管道

### Demo检查清单
- [ ] 功能正常运行
- [ ] 测试覆盖率>75%
- [ ] CI/CD管道通过
- [ ] 代码已合并到main分支
- [ ] 准备好回答客户问题

---

## 日常站会安排

**时间**: 每周二、四下午3点
**时长**: 15分钟
**内容**: 
- 昨天完成了什么
- 今天计划做什么
- 有什么阻碍

---

## 需要帮助？

- 产品需求问题 → 联系Product Owner (zfan0830)
- Scrum流程问题 → 联系Scrum Master
- 技术/CI/CD问题 → 团队讨论

记住：Week 10必须向导师演示可工作的软件！
