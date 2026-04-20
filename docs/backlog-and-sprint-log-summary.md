# VSAS 项目 Backlog 和 Sprint Log 总结

## 📋 Product Backlog（产品待办事项）

**位置**: `docs/sprints/product-backlog.md`

### 优先级：High (Must Have)

#### Epic 1: User Management（用户管理）
- **US-001**: 用户注册 (5 points) ✅ 已完成
- **US-002**: 用户登录 (3 points) ✅ 已完成
- **US-003**: 访客访问 (2 points) ✅ 已完成
- **US-004**: 管理员功能 (8 points) ✅ 已完成

#### Epic 2: Digital Scroll Management（卷轴管理）
- **US-005**: 上传卷轴 (5 points) ✅ 已完成
- **US-006**: 编辑卷轴 (3 points) ✅ 已完成
- **US-007**: 删除卷轴 (2 points) ✅ 已完成

#### Epic 3: Scroll Seeker（卷轴搜索）
- **US-008**: 查看卷轴 (3 points) ✅ 已完成
- **US-009**: 下载卷轴 (3 points) ⏳ 部分完成

### 优先级：Medium (Should Have)
- **US-010**: 搜索过滤 (5 points) ✅ 已完成
- **US-011**: 预览卷轴 (5 points) ✅ 已完成
- **US-012**: 更新资料 (3 points) ✅ 已完成

### 优先级：Low (Nice to Have)
- **US-013**: 现代化UI (8 points) - 未实现
- **US-014**: 上传/下载历史 (3 points) - 未实现

---

## 📅 Sprint Log（Sprint 日志）

### Sprint 1 (Week 9-10) ✅ 完成

**Sprint Goal**: 实现核心用户管理功能，包括注册、登录和访客访问

**Sprint Backlog**:
- US-001: 用户注册 (5 points) - Rory
- US-002: 用户登录 (3 points) - Leon
- US-003: 访客访问 (2 points) - Kaffa
- 基础UI框架 - Kaffa

**完成情况**:
- ✅ 所有用户故事完成
- ✅ 测试覆盖率: 96% (超过75%要求)
- ✅ 总测试数: 92个，通过率100%
- ✅ Story Points完成: 10/10 (100%)

**Sprint Log位置**: `docs/sprints/sprint-1-summary.md`

**关键事件**:
- Sprint Planning: 确定Sprint 1目标和任务分配
- Daily Standups: 团队每日沟通进度
- Sprint Review: Week 10向tutor演示
- Sprint Retrospective: 总结经验和改进点

**成果**:
- 完整的用户管理系统
- 密码加密（BCrypt）
- 访客访问模式
- 基础UI框架

---

### Sprint 2 (Week 10-11) ✅ 完成

**Sprint Goal**: 实现核心卷轴管理功能，包括上传、查看、编辑和删除

**Sprint Backlog**:
- US-005: 上传卷轴 (5 points) - Rory
- US-006: 编辑卷轴 (3 points) - Kaffa
- US-007: 删除卷轴 (2 points) - Kaffa
- US-008: 查看卷轴 (3 points) - Kaffa

**完成情况**:
- ✅ 所有用户故事完成
- ✅ 测试覆盖率: >75%
- ✅ Story Points完成: 13/13 (100%)

**Sprint Log位置**: `docs/sprints/sprint-2-plan.md`

**关键事件**:
- Sprint Planning: 确定Sprint 2目标和任务分配
- Daily Standups: 团队每日沟通
- Sprint Review: Week 11向tutor演示
- Sprint Retrospective: 总结经验和改进

**成果**:
- 完整的卷轴管理系统
- 文件上传功能（10MB限制）
- 权限控制（只能编辑/删除自己的卷轴）
- 卷轴查看功能

---

### Sprint 3 (Week 11-12) ✅ 基本完成

**Sprint Goal**: 完成所有剩余核心功能，准备最终演示

**Sprint Backlog**:
- US-004: 管理员功能 (8 points) - Rory
- US-009: 下载卷轴 (3 points) - Leon ⏳ 部分完成
- US-010: 搜索过滤 (5 points) - Kaffa
- US-011: 预览卷轴 (5 points) - Leon
- US-012: 更新资料 (3 points) - Kaffa

**完成情况**:
- ✅ 4个用户故事100%完成
- ⏳ 1个用户故事部分完成（US-009下载功能，UI完成，Service层部分完成）
- ✅ 测试覆盖率: >75%
- ✅ Story Points完成: 24/24 (~92%)

**Sprint Log位置**: `docs/sprint-3-report-sections.md`

**关键事件**:
- Sprint Planning: 确定Sprint 3目标和任务分配
- Daily Standups: 团队每日沟通
- Sprint Review: Week 12向tutor演示（最终演示）
- Sprint Retrospective: 总结整个项目经验

**成果**:
- 完整的管理员管理系统
- 多条件搜索功能
- 预览功能（文本和二进制文件）
- 用户资料更新功能
- 下载功能（部分完成）

---

## 📊 Backlog 和 Sprint 总结

### Product Backlog 状态

| 优先级 | 用户故事数 | 已完成 | 进行中 | 未开始 |
|--------|-----------|--------|--------|--------|
| High | 9 | 8 | 1 | 0 |
| Medium | 3 | 3 | 0 | 0 |
| Low | 2 | 0 | 0 | 2 |
| **总计** | **14** | **11** | **1** | **2** |

### Sprint 完成情况

| Sprint | 计划Story Points | 完成Story Points | 完成率 |
|--------|-----------------|-----------------|--------|
| Sprint 1 | 10 | 10 | 100% |
| Sprint 2 | 13 | 13 | 100% |
| Sprint 3 | 24 | 22 | 92% |
| **总计** | **47** | **45** | **96%** |

---

## 📝 Sprint Log 详细内容

### Sprint 1 Log 包含：
- ✅ 完成的用户故事详情
- ✅ 技术成就（测试覆盖率96%）
- ✅ 团队贡献记录
- ✅ Sprint Retrospective（做得好的和改进的）
- ✅ Sprint Burndown Chart
- ✅ 经验教训

### Sprint 2 Log 包含：
- ✅ Sprint Planning详情
- ✅ 任务分配
- ✅ 验收标准
- ✅ 时间表
- ✅ 风险管理

### Sprint 3 Log 包含：
- ✅ Sprint Goals
- ✅ 用户故事详情
- ✅ 实现细节
- ✅ 验收标准
- ✅ 用户故事依赖关系

---

## 🎯 关键Scrum Artefacts

### 1. Product Backlog
- **位置**: `docs/sprints/product-backlog.md`
- **内容**: 所有用户故事，按优先级排序
- **状态**: 持续更新

### 2. Sprint Backlog
- **位置**: 每个Sprint的计划文档
- **内容**: 当前Sprint要完成的用户故事
- **状态**: 每个Sprint开始时创建

### 3. Sprint Log/Report
- **位置**: 
  - Sprint 1: `docs/sprints/sprint-1-summary.md`
  - Sprint 2: `docs/sprints/sprint-2-plan.md`
  - Sprint 3: `docs/sprint-3-report-sections.md`
- **内容**: Sprint目标、完成情况、团队贡献、经验教训

### 4. Definition of Done
- **标准**:
  - [x] 代码编写并通过review
  - [x] 单元测试编写且通过
  - [x] 代码覆盖率 >75%
  - [x] 集成到主分支无冲突
  - [x] 功能可演示
  - [x] 文档已更新

---

## 📍 文档位置总结

| 文档类型 | 文件位置 |
|---------|---------|
| **Product Backlog** | `docs/sprints/product-backlog.md` |
| **Sprint 1 Log** | `docs/sprints/sprint-1-summary.md` |
| **Sprint 2 Plan** | `docs/sprints/sprint-2-plan.md` |
| **Sprint 3 Report** | `docs/sprint-3-report-sections.md` |
| **Sprint 3 Tasks** | `docs/sprint-3-task-allocation.md` |
| **团队任务** | `docs/sprints/team-tasks.md` |

---

**文档创建日期**: 2025-11-02  
**项目**: VSAS (Virtual Scroll Access System)  
**团队**: T29-07


