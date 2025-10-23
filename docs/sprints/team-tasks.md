# 3人团队任务分配说明

## 团队成员
- **Kaffa**: Product Owner
- **Rory**: Scrum Master  
- **Leon**: Developer

---

## Sprint 1 - 已完成 ✅

### 完成的User Stories
- ✅ **US-001**: 用户注册功能
- ✅ **US-002**: 用户登录功能
- ✅ **US-003**: 访客访问功能
- ✅ **基础UI框架**: ConsoleView实现

### 测试结果
- **总测试数**: 92个
- **通过率**: 100%
- **代码覆盖率**: 96% (超过75%要求)

### 已创建的核心文件
- `src/main/java/com/vsas/Main.java`
- `src/main/java/com/vsas/model/User.java`
- `src/main/java/com/vsas/model/Scroll.java`
- `src/main/java/com/vsas/service/UserService.java`
- `src/main/java/com/vsas/repository/UserRepository.java`
- `src/main/java/com/vsas/repository/InMemoryUserRepository.java`
- `src/main/java/com/vsas/utils/PasswordUtils.java`
- `src/main/java/com/vsas/view/ConsoleView.java`
- `src/main/java/com/vsas/controller/MainController.java`
- 完整的测试套件（10个测试类）

---

## Sprint 2 - 当前任务分配（已调整）

### 1. Kaffa (Product Owner) - 编辑和删除滚动条
**Sprint 2任务**: US-006 编辑 + US-007 删除滚动条 (5 Story Points)

**需要完成**:
1. **实现编辑功能 (US-006)**
   - 在 `ScrollService.java` 中实现 `updateScroll()` 方法
   - 更新 `ConsoleView` 的编辑相关方法
   - 实现权限验证（只允许所有者编辑）
   - 可以更新文件内容和名称
   - 记录更新时间

2. **实现删除功能 (US-007)**
   - 在 `ScrollService.java` 中实现 `deleteScroll()` 方法
   - 创建删除确认UI
   - 实现权限验证（只允许所有者删除）
   - 从repository中移除数据

3. **编写测试**
   - 更新 `src/test/java/com/vsas/service/ScrollServiceTest.java`
   - 测试编辑和删除的各种场景
   - 测试权限控制
   - 确保代码覆盖率>75%

4. **Product Owner职责**
   - 验收所有Sprint 2功能
   - 准备Sprint Review演示
   - 与导师（客户）沟通需求

**分支**: `feature/US-006-007-edit-delete-scrolls`

---

### 2. Leon (Developer) - 上传滚动条 + 密码匿名
**Sprint 2任务**: US-005 上传滚动条 + 密码输入匿名显示 (6 Story Points)

**需要完成**:
1. **实现上传功能**
   - 创建 `src/main/java/com/vsas/repository/ScrollRepository.java` 接口
   - 实现 `src/main/java/com/vsas/repository/InMemoryScrollRepository.java`
   - 创建 `src/main/java/com/vsas/service/ScrollService.java`
   - 在 `ScrollService.java` 中实现 `uploadScroll()` 方法
   - 更新 `ConsoleView.uploadScroll()` 方法

2. **文件处理**
   - 实现文件读取
   - 二进制数据存储
   - 生成唯一Scroll ID
   - 设置文件大小限制

3. **权限控制**
   - 只有登录用户可以上传
   - Guest用户禁止上传

4. **密码匿名显示功能**
   - 在用户输入密码时显示为 `*****`
   - 可以使用 `Console.readPassword()` 或自定义实现
   - 在注册和登录时都要应用

5. **编写测试**
   - 创建 `src/test/java/com/vsas/repository/ScrollRepositoryTest.java`
   - 测试上传的各种场景
   - 确保代码覆盖率>75%

**分支**: `feature/US-005-upload-scrolls-password-mask`

---

### 3. Rory (Scrum Master) - 查看滚动条 + Sprint 2 Report
**Sprint 2任务**: US-008 查看滚动条 + Sprint 2报告 (5 Story Points)

**需要完成**:

1. **实现查看功能 (US-008)**
   - 在 `ScrollService.java` 中实现 `getAllScrolls()` 方法
   - 在 `ScrollService.java` 中实现 `getScrollById()` 方法
   - 更新 `ConsoleView.viewScrolls()` 方法
   - 显示所有滚动条列表（名称、ID、上传者、日期）
   - 显示单个滚动条详细信息
   - Guest用户也可以查看

2. **编写测试**
   - 更新 `src/test/java/com/vsas/service/ScrollServiceTest.java`
   - 测试查看的各种场景
   - 测试Guest用户访问
   - 确保代码覆盖率>75%

3. **Sprint 2 Report**
   - 编写 `docs/sprints/sprint-2-summary.md`
   - 记录Sprint 2的成就和挑战
   - 统计测试覆盖率和完成情况
   - 准备演示材料

4. **Scrum Master职责**
   - 组织Sprint 2每日站会
   - 更新看板（Jira/Trello）
   - 协助解决团队阻碍
   - 准备Sprint Review

**分支**: `feature/US-008-view-scrolls`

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
