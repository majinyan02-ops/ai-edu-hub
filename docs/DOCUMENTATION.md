# 文档任务清单

> **原则：文档与代码同步开发，不允许"先写代码后补文档"。**
>
> 每个开发步骤完成后，必须检查本清单中对应的文档任务是否已完成。

---

## 文档总览

| # | 文档 | 路径 | 触发步骤 | 状态 |
|---|------|------|----------|------|
| 1 | README.md | `README.md` | 第 1 步（骨架）初稿 → 第 7 步定稿 | ✅ 初稿已完成 |
| 2 | 架构设计文档 | `docs/architecture.md` | 第 1 步 | ✅ 已完成 |
| 3 | API 接口文档 | `docs/api-guide.md` | 第 2-6 步（逐模块追加） | ✅ 已完成（user + gateway + course + trade + ai） |
| 4 | 开发环境指南 | `docs/dev-guide.md` | 第 1 步 | ✅ 已完成 |
| 5 | 数据库设计文档 | `docs/database.md` | 第 1 步（建表阶段） | ✅ 已完成 |
| 6 | AI 智能体设计文档 | `docs/ai-agent-design.md` | 第 6 步 | ✅ 已完成 |
| 7 | 部署指南 | `docs/deploy-guide.md` | 第 7 步 | ⬜ 待完成 |
| 8 | 常见问题 FAQ | `docs/faq.md` | 第 2 步开始积累 | ✅ 已完成 |
| 9 | CHANGELOG.md | `CHANGELOG.md` | 每个里程碑 | ✅ 已完成 |
| 10 | 面试准备文档 | `docs/interview-prep.md` | 第 7 步 | ⬜ 待完成 |
| 11 | 前端技术方案 | `docs/frontend-design.md` | 前端开发前 | ✅ 已完成 |
| 12 | 高并发增强方案 | `docs/high-concurrency.md` | 性能优化 | ✅ 已完成 |

---

## 各文档详细要求

### 1. README.md

**路径：** `README.md`
**触发：** 第 1 步创建骨架后写初稿，第 7 步集成测试后定稿

**必须包含：**
- [x] 项目简介（一句话 + 一段话）
- [x] 业务闭环流程图（ASCII art 或 Mermaid）
- [x] 技术栈表格
- [x] 模块结构图
- [x] 快速开始（环境要求 + 启动步骤）
- [x] API 概览（主要端点列表）
- [x] 项目亮点（AI 多智能体、分布式事务、RAG 等）
- [x] 架构图（Mermaid 或图片）

---

### 2. 架构设计文档

**路径：** `docs/architecture.md`
**触发：** 第 1 步完成骨架后

**必须包含：**
- [x] 微服务拆分决策（为什么拆成 4 个服务）
- [x] 服务间调用关系图（Mermaid）
- [x] 技术选型理由（为什么选 Nacos/Seata/XXL-Job 等）
- [x] 数据流图（用户请求 → 网关 → 服务 → 数据库）
- [x] AI 智能体架构概览（路由 → 推荐/咨询/购买）
- [x] 分布式事务方案（Seata AT 模式说明）
- [x] 缓存策略（Redis 分布式锁、向量存储）
- [x] 消息队列设计（课程变更通知）

---

### 3. API 接口文档

**路径：** `docs/api-guide.md`
**触发：** 第 2 步开始，每完成一个模块追加该模块的 API

**必须包含（每个端点）：**
- [ ] 端点路径和方法
- [ ] 请求参数（Query/Body/Path）
- [ ] 请求示例（curl 命令）
- [ ] 响应示例（JSON）
- [ ] 错误码说明
- [ ] 认证要求（是否需要 Token）

**模块清单：**
- [x] edu-user（4 个端点）
- [x] edu-course（10 个端点）
- [x] edu-trade（5 个端点）
- [x] edu-ai（6 个端点）
- [ ] edu-course（8 个端点）
- [ ] edu-trade（5 个端点）
- [ ] edu-ai（6 个端点）
- [x] 网关路由规则

---

### 4. 开发环境指南

**路径：** `docs/dev-guide.md`
**触发：** 第 1 步

**必须包含：**
- [x] 必需软件清单及版本（JDK 17, Maven 3.9+, MySQL 8.0 等）
- [x] 各组件安装步骤（Windows/Mac/Linux）
- [x] Docker Compose 一键启动基础设施
- [x] 项目克隆和导入
- [x] 启动顺序说明
- [x] 各模块默认端口
- [x] 常用命令（mvn、curl 测试等）
- [x] 常见环境问题排查

---

### 5. 数据库设计文档

**路径：** `docs/database.md`
**触发：** 第 1 步（与 SQL 脚本同步编写）

**必须包含：**
- [x] ER 图（Mermaid erDiagram）
- [x] 6 张表逐一说明（字段、类型、注释、索引）
- [x] 索引策略说明
- [x] Seata undo_log 表说明
- [x] 种子数据说明
- [x] 字符集和存储引擎选择

---

### 6. AI 智能体设计文档

**路径：** `docs/ai-agent-design.md`
**触发：** 第 6 步（AI 服务开发）

**必须包含：**
- [ ] 多智能体架构图
- [ ] 意图路由设计（RouteAgent 规则）
- [ ] 4 个 Agent 职责和 System Prompt 设计
- [ ] Function Calling 流程（CourseTools + OrderTools）
- [ ] RAG 向量化方案（Redis Vector Store + DashScope Embedding）
- [ ] SSE 流式输出流程（包含 doFirst → takeWhile → doOnComplete 链路）
- [ ] 工具结果回传机制（ToolResultHolder）
- [ ] 会话管理和记忆（ChatMemory + MessageWindowChatMemory）
- [ ] 停止生成机制（GENERATE_STATUS）

---

### 7. 部署指南

**路径：** `docs/deploy-guide.md`
**触发：** 第 7 步

**必须包含：**
- [ ] Docker Compose 完整编排（所有基础设施 + 6 个微服务）
- [ ] 环境变量配置说明
- [ ] Nacos 配置中心配置项
- [ ] 生产环境注意事项
- [ ] 日志收集方案
- [ ] 健康检查和监控
- [ ] 扩容建议

---

### 8. 常见问题 FAQ

**路径：** `docs/faq.md`
**触发：** 第 2 步开始，遇到问题随时记录

**必须包含：**
- [ ] 环境启动类问题
- [ ] 各组件连接问题
- [ ] 常见报错及解决方案
- [ ] 调试技巧

---

### 9. CHANGELOG.md

**路径：** `CHANGELOG.md`
**触发：** 每个开发步骤完成时追加

**格式：**
```markdown
## [版本] - YYYY-MM-DD
### Added
- 新增 xxx 功能
### Changed
- 修改 xxx
### Fixed
- 修复 xxx
```

---

### 10. 面试准备文档

**路径：** `docs/interview-prep.md`
**触发：** 第 7 步

**必须包含：**
- [ ] 项目概述（1 分钟版本 + 3 分钟版本）
- [ ] 技术亮点总结（AI 多智能体、分布式事务、RAG 等）
- [ ] 个人职责和贡献点
- [ ] 常见面试问题及回答
- [ ] 项目难点和解决方案
- [ ] 架构图辅助讲解

---

## 开发步骤 ↔ 文档对照表

| 开发步骤 | 完成后必须检查的文档 |
|----------|---------------------|
| 第 1 步：项目骨架 | README（初稿）、architecture.md、dev-guide.md、database.md |
| 第 2 步：用户服务 | api-guide.md（追加 user）、faq.md（开始积累） |
| 第 3 步：网关 | api-guide.md（追加网关路由） |
| 第 4 步：课程服务 | api-guide.md（追加 course） |
| 第 5 步：交易服务 | api-guide.md（追加 trade） |
| 第 6 步：AI 服务 | api-guide.md（追加 ai）、ai-agent-design.md |
| 第 7 步：集成测试 | README（定稿）、deploy-guide.md、interview-prep.md、CHANGELOG（汇总） |

---

## 检查机制

1. **每次对话开始时**：CLAUDE.md 会提醒检查本文档
2. **每个开发步骤完成后**：必须逐项核对上方对照表
3. **状态更新**：完成文档后将 `⬜ 待完成` 改为 `✅ 已完成`
4. **禁止行为**：不允许"先写代码，文档以后补"——文档与代码是同一交付物