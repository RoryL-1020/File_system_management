# Sprint 2 Planning - Scroll Management

## Sprint Duration
- **Start**: Week 10 Tutorial
- **End**: Week 11 Tutorial
- **Sprint Review**: Week 11 Tutorial with tutor

## Sprint Goal
实现核心滚动条管理功能，包括上传、查看、编辑和删除功能。

---

## 团队成员与角色分配

### 成员1: Kaffa (Product Owner) 
**Sprint 2主要任务**: Scroll查看功能 + 产品管理

### 成员2: Rory (Scrum Master)
**Sprint 2主要任务**: Scroll上传功能 + Scrum流程管理

### 成员3: Leon (Developer)
**Sprint 2主要任务**: Scroll编辑/删除功能 + 技术支持

---

## Sprint 2 Backlog - 工作量平衡分配

### 任务1: US-008 查看滚动条功能 (3 points)
**分配给**: **Kaffa (Product Owner)**

**需要实现的功能**:
- [ ] 创建Scroll查看页面UI
- [ ] 实现ScrollService.getAllScrolls()方法
- [ ] 实现ScrollService.getScrollById()方法
- [ ] 显示滚动条列表（名称、ID、上传者、日期）
- [ ] 实现分页功能（如果滚动条很多）
- [ ] 显示滚动条详细信息

**主要文件**:
```
src/main/java/com/vsas/service/ScrollService.java (新建)
src/main/java/com/vsas/view/ConsoleView.java (更新viewScrolls方法)
src/test/java/com/vsas/service/ScrollServiceTest.java (新建)
```

**验收标准**:
- 用户可以查看所有滚动条列表
- 显示滚动条的基本信息（名称、ID、上传者、上传日期）
- 可以查看单个滚动条的详细信息
- Guest用户也可以查看列表
- 测试覆盖率 >75%

**Story Points**: 3

---

### 任务2: US-005 上传滚动条功能 (5 points)
**分配给**: **Rory (Scrum Master)**

**需要实现的功能**:
- [ ] 创建文件上传UI界面
- [ ] 实现ScrollService.uploadScroll()方法
- [ ] 实现文件读取和二进制存储
- [ ] 生成唯一的Scroll ID
- [ ] 验证文件大小限制
- [ ] 显示上传进度/成功消息
- [ ] 只有登录用户可以上传

**主要文件**:
```
src/main/java/com/vsas/service/ScrollService.java (添加upload方法)
src/main/java/com/vsas/repository/ScrollRepository.java (新建)
src/main/java/com/vsas/repository/InMemoryScrollRepository.java (新建)
src/main/java/com/vsas/view/ConsoleView.java (更新uploadScroll方法)
src/test/java/com/vsas/service/ScrollServiceTest.java (添加测试)
src/test/java/com/vsas/repository/ScrollRepositoryTest.java (新建)
```

**验收标准**:
- 登录用户可以选择并上传文件
- 每个滚动条获得唯一ID
- 用户需要提供滚动条名称
- 系统记录上传者和时间
- Guest用户无法上传
- 测试覆盖率 >75%

**Story Points**: 5

**Scrum Master额外职责**:
- 组织Sprint 2的每日站会
- 更新看板（Jira/Trello）
- 协助解决团队阻碍

---

### 任务3: US-006 & US-007 编辑和删除滚动条 (5 points)
**分配给**: **Leon (Developer)**

**需要实现的功能**:

#### US-006: 编辑滚动条 (3 points)
- [ ] 创建编辑UI界面
- [ ] 实现ScrollService.updateScroll()方法
- [ ] 只允许所有者编辑自己的滚动条
- [ ] 可以更新文件内容
- [ ] 可以更改滚动条名称
- [ ] 记录更新时间

#### US-007: 删除滚动条 (2 points)
- [ ] 创建删除确认UI
- [ ] 实现ScrollService.deleteScroll()方法
- [ ] 只允许所有者删除自己的滚动条
- [ ] 删除前要求确认
- [ ] 从repository中移除

**主要文件**:
```
src/main/java/com/vsas/service/ScrollService.java (添加update和delete方法)
src/main/java/com/vsas/view/ConsoleView.java (更新myScrolls、编辑和删除方法)
src/main/java/com/vsas/controller/MainController.java (可能需要添加权限检查)
src/test/java/com/vsas/service/ScrollServiceTest.java (添加测试)
```

**验收标准**:
- 所有者可以编辑自己的滚动条
- 所有者可以删除自己的滚动条
- 无法编辑/删除他人的滚动条
- 删除前显示确认提示
- 更新后记录修改时间
- 测试覆盖率 >75%

**Story Points**: 5 (US-006: 3分 + US-007: 2分)

---

## 共同任务（所有成员）

### 技术基础设施
**需要共同完成**:

1. **Scroll模型扩展**
   - 确保`Scroll.java`模型包含所有必要字段
   - 添加文件内容存储机制
   - 文件路径：`src/main/java/com/vsas/model/Scroll.java`（已存在，需要验证）

2. **ScrollRepository接口**
   - 定义CRUD操作接口
   - 初期使用InMemory实现
   - 文件路径：`src/main/java/com/vsas/repository/ScrollRepository.java`

3. **Controller集成**
   - 更新MainController以支持滚动条操作
   - 确保权限检查正确实现

---

## Main Targets（供成员自己细化分配）

每个成员在完成主要任务后，可以从以下目标中选择：

### 增强功能目标
1. **文件类型验证** - 验证上传的文件类型
2. **文件大小限制** - 限制上传文件的最大大小（如10MB）
3. **错误处理改进** - 更友好的错误消息和异常处理
4. **日志记录** - 为所有滚动条操作添加详细日志
5. **数据持久化** - 将滚动条数据保存到文件或数据库

### UI/UX改进目标
1. **上传进度显示** - 显示文件上传的进度百分比
2. **批量操作** - 允许批量删除滚动条
3. **排序功能** - 按日期、名称排序滚动条列表
4. **搜索预览** - 在搜索结果中显示滚动条预览（为Sprint 3准备）

### 测试增强目标
1. **集成测试** - 端到端的滚动条管理流程测试
2. **性能测试** - 测试大文件上传性能
3. **边界测试** - 测试极限情况（空文件、超大文件等）
4. **安全测试** - 测试权限控制是否正确

### 文档目标
1. **API文档** - 为ScrollService编写JavaDoc
2. **用户手册** - 创建滚动条功能使用指南
3. **测试报告** - 生成详细的测试覆盖率报告

---

## Sprint 2 分支策略

```
main
  └── development
       ├── feature/US-005-upload-scrolls (Rory)
       ├── feature/US-006-edit-scrolls (Leon)
       ├── feature/US-007-delete-scrolls (Leon)
       └── feature/US-008-view-scrolls (Kaffa)
```

---

## 工作量估算

| 成员 | 主要任务 | Story Points | 额外职责 | 总工作量 |
|------|---------|-------------|---------|---------|
| Kaffa | US-008 查看 | 3 | Product Owner职责 | 平衡 |
| Rory | US-005 上传 | 5 | Scrum Master职责 | 平衡 |
| Leon | US-006 + US-007 | 5 | 技术支持 | 平衡 |

**总计**: 13 Story Points

**说明**: 虽然Kaffa的story points较少(3)，但作为Product Owner需要：
- 验收所有功能
- 与客户（导师）沟通
- 确保产品方向正确
- 准备Sprint Review演示

---

## 定义完成 (Definition of Done)

对于所有Story，完成的定义：
- [ ] 功能代码已编写并通过review
- [ ] 单元测试已编写且通过
- [ ] 代码覆盖率 >75%
- [ ] 集成到主分支无冲突
- [ ] 功能在实际运行中可演示
- [ ] 相关文档已更新

---

## Sprint 2 时间表

### Week 10 (Sprint开始)
**周一-周二**:
- 所有成员：Sprint Planning会议
- 创建各自的功能分支
- 开始设计和编码

**周三-周四**:
- Daily Standup (Rory组织)
- 继续开发
- 互相代码review

**周五**:
- 完成基本功能
- 开始编写测试

### Week 11 (Sprint结束)
**周一**:
- 完成所有编码和测试
- 代码覆盖率检查

**周二**:
- 集成所有功能到development分支
- 解决集成问题

**周三**:
- 合并到main分支
- 准备Sprint Review演示

**周四/周五**:
- Sprint Review (向导师演示)
- Sprint Retrospective (团队回顾)

---

## 每日站会安排

**时间**: 每周二、四下午3点  
**时长**: 15分钟  
**主持**: Rory (Scrum Master)

**格式**（每人轮流）:
1. 昨天完成了什么？
2. 今天计划做什么？
3. 有什么阻碍吗？

---

## 风险管理

### 识别的风险
1. **文件存储复杂性** - 处理二进制文件可能比预期复杂
   - **缓解**: 从简单的字节数组存储开始，后期优化
   
2. **权限控制** - 确保用户只能编辑/删除自己的滚动条
   - **缓解**: 在每个操作中验证userId
   
3. **内存限制** - InMemory存储可能不足以存储大文件
   - **缓解**: 设置文件大小限制，考虑文件系统存储

4. **时间紧张** - 3人完成4个user stories可能紧张
   - **缓解**: 优先实现核心功能，UI可以简化

---

## Sprint 2 Demo准备

### 演示场景（Week 11 Tutorial）

**场景1: 上传滚动条** (Rory演示)
1. 以登录用户身份登录
2. 选择"Upload Scroll"
3. 选择文件并提供名称
4. 显示上传成功消息

**场景2: 查看滚动条** (Kaffa演示)
1. 查看所有滚动条列表
2. 选择一个滚动条查看详情
3. 演示Guest也可以查看

**场景3: 编辑和删除** (Leon演示)
1. 查看"My Scrolls"
2. 编辑自己的滚动条
3. 尝试删除（显示确认）
4. 演示无法编辑他人的滚动条

### Demo检查清单
- [ ] 所有功能正常运行
- [ ] 测试覆盖率 >75%
- [ ] CI/CD管道通过
- [ ] 代码已合并到main分支
- [ ] 准备好回答导师问题
- [ ] 每人准备2-3分钟演讲

---

## 成功标准

Sprint 2被视为成功，如果：
1. ✅ 所有4个User Stories完成并演示
2. ✅ 代码覆盖率维持 >75%
3. ✅ 所有测试通过
4. ✅ 功能集成无重大bug
5. ✅ 导师对演示满意
6. ✅ 团队合作顺畅

---

## 下一步行动

### 立即行动（Week 10开始）
1. **所有成员**: 
   - 阅读本Sprint计划
   - 参加Sprint Planning会议
   - 创建个人功能分支

2. **Kaffa (Product Owner)**:
   - 创建 `feature/US-008-view-scrolls` 分支
   - 开始实现ScrollService基础

3. **Rory (Scrum Master)**:
   - 创建 `feature/US-005-upload-scrolls` 分支
   - 设置Sprint 2看板
   - 安排第一次站会

4. **Leon (Developer)**:
   - 创建 `feature/US-006-edit-scrolls` 和 `feature/US-007-delete-scrolls` 分支
   - 可以考虑在同一个分支完成两个功能

---

## 参考资料

- Product Backlog: `docs/sprints/product-backlog.md`
- Sprint 1 总结: `docs/sprints/sprint-1-summary.md` (待创建)
- 代码规范: 遵循Sprint 1的编码风格
- Git工作流: 继续使用feature分支工作流

---

**创建日期**: 2025-10-22  
**计划制定者**: Team T29-07  
**批准者**: Product Owner (Kaffa)

祝Sprint 2顺利！ 🚀

