# Sprint 1 Demo Tutorial - Product Owner展示指南

## 演示时长：5-10分钟

## 演示前准备

### 1. 确保项目可以运行
```bash
# 在项目根目录
./gradlew build
./gradlew test
```

### 2. 准备展示材料
- 打开IDE显示代码结构
- 准备覆盖率报告：`build/reports/jacoco/test/html/index.html`
- 准备GitHub页面：https://github.sydney.edu.au/zfan0830/A2-T29-07

## 演示流程

### 第1部分：项目概览（1分钟）

**开场白：**
"大家好，我是Product Owner，负责产品规划和UI框架开发。在Sprint 1中，我完成了基础UI框架和访客功能的实现。"

**展示项目结构：**
```
展示IDE中的项目结构：
- src/main/java/com/vsas/view/ConsoleView.java (我的主要工作)
- src/test/java/com/vsas/view/ (4个测试类)
- docs/sprints/ (产品文档)
```

### 第2部分：运行演示（3-4分钟）

#### 启动应用程序
```bash
./gradlew run
```

#### 演示流程脚本：

**1. 展示欢迎界面**
```
================================================
    Virtual Scroll Access System (VSAS)
         Welcome to the Library of Agility
================================================
```
说明："这是我实现的欢迎界面，体现了项目的主题。"

**2. 展示访客菜单**
```
=== VSAS Main Menu ===
1. Login
2. Register
3. Browse as Guest
4. View Scrolls (Guest)
5. Exit
```
说明："这是访客看到的主菜单，提供了5个选项。"

**3. 演示访客浏览（输入3）**
说明："现在我演示US-003访客功能的实现。"
- 系统提示：`You are now browsing as a guest. You can view scrolls but cannot upload or download.`
- 展示状态变为：`Status: Guest User`

**4. 演示访客查看卷轴（输入4）**
```
=== View Scrolls (Guest Mode) ===
Scroll listing will be implemented in Sprint 2.
As a guest, you can only preview scrolls.
```
说明："访客可以查看卷轴列表，但不能下载，这符合需求规格。"

**5. 演示登录/注册占位符（退出后重新进入，选择1或2）**
说明："登录和注册功能已预留接口，将由其他团队成员在Sprint 1中实现。"

**6. 演示已登录用户界面（如果时间允许）**
通过代码快速创建一个登录用户来展示主菜单：
```
=== Main Menu ===
User: Test User [REGULAR]
1. View Scrolls
2. Upload Scroll
3. My Scrolls
4. My Profile
5. Logout
6. Exit
```

### 第3部分：代码质量展示（2分钟）

**1. 展示测试覆盖率**
- 打开浏览器显示覆盖率报告
- 强调："整体覆盖率达到90%，远超75%的要求"
- 特别指出ConsoleView达到98%覆盖率

**2. 展示测试代码**
快速展示一个测试类，说明测试的全面性：
```java
// ConsoleViewIntegrationTest.java
@Test
void testCompleteGuestUserFlow() {
    // 完整的用户流程测试
}
```

### 第4部分：Sprint 1成果总结（1分钟）

**完成的用户故事：**
- ✅ US-003: 访客访问功能（2故事点）
- ✅ 基础UI框架

**技术成就：**
- 204行核心UI代码
- 900+行测试代码
- 90%代码覆盖率
- 完整的菜单导航系统

**为团队准备的基础：**
- UserService接口（Scrum Master实现注册）
- UserRepository接口（Developer实现登录）
- 完整的项目结构和CI/CD配置

### 第5部分：Q&A（1-2分钟）

**可能的问题和回答：**

Q: "为什么选择控制台UI而不是图形界面？"
A: "根据需求，可以使用控制台或图形界面。控制台UI开发更快，便于在Sprint 1快速实现核心功能。"

Q: "访客为什么不能下载卷轴？"
A: "这是产品需求的一部分，访客只能预览，需要注册登录才能下载，这有助于用户管理和统计。"

Q: "其他团队成员的进度如何？"
A: "我已经为他们准备好了所有接口和基础代码，他们可以直接基于我的框架实现登录和注册功能。"

## 演示技巧

1. **保持节奏**：不要在细节上停留太久
2. **强调成果**：突出90%覆盖率和完整的UI实现
3. **展示协作**：说明如何为团队成员准备基础
4. **准备备选方案**：如果程序出错，准备截图备用

## 快速命令参考

```bash
# 构建项目
./gradlew build

# 运行测试
./gradlew test

# 生成覆盖率报告
./gradlew jacocoTestReport

# 运行应用
./gradlew run
```

## 一句话总结
"在Sprint 1中，我作为Product Owner成功实现了完整的UI框架和访客功能，达到90%测试覆盖率，为团队后续开发打下了坚实基础。"
