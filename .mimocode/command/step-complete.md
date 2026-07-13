---
description: 完成一个开发步骤后的文档和验证检查清单。用法：/step-complete <步骤号> <步骤名称>
---

# 步骤完成检查清单

你刚完成第 $1 步（$2）的代码开发。现在执行以下检查清单，确保文档与代码同步交付。

## 前置条件

- 代码已编写完成，编译通过
- 已知的踩坑记录已整理

## 检查清单

### 1. 更新 API 文档

读取 `docs/api-guide.md`，追加本步骤新增的所有 API 端点。每个端点必须包含：
- 端点路径和 HTTP 方法
- 请求参数（Query / Body / Path）
- 请求示例（curl）
- 响应示例（JSON）
- 认证要求（是否需要 Token）

### 2. 更新 FAQ

读取 `docs/faq.md`，追加本步骤遇到的问题和解决方案。格式：

```markdown
### Q{N}: {问题标题}

**原因：** {根本原因}

**解决：** {解决方案}
```

### 3. 更新 CHANGELOG

读取 `CHANGELOG.md`，在顶部追加本步骤的变更记录：

```markdown
## [0.{N}.0] - {YYYY-MM-DD}

### Added
- {新增内容}
### Changed
- {修改内容}
### Fixed
- {修复内容}
```

版本号规则：步骤 1 → 0.1.0，步骤 2 → 0.2.0，以此类推。

### 4. 创建步骤总结

创建 `docs/steps/STEP-{N}-summary.md`，包含：

```markdown
# 第 {N} 步总结：{步骤名称}

**完成日期：** {YYYY-MM-DD}
**验证标准：** `mvn clean install -DskipTests` 成功

---

## 创建的文件

| 目录 | 文件 | 用途 |
|------|------|------|
| ... | ... | ... |

---

## 踩坑记录

### 1. {问题标题}

**问题：** {现象}
**原因：** {根本原因}
**解决：** {解决方案}

---

## 与 SPEC 的差异

- {差异说明}

---

## 编译结果

{粘贴 mvn 编译输出}

---

## 第 {N+1} 步注意事项

- {注意事项}
```

### 5. 更新文档状态

读取 `docs/DOCUMENTATION.md`，将本步骤对应的文档任务状态从 `⬜ 待完成` 改为 `✅ 已完成`。对照表：

| 开发步骤 | 需更新的文档 |
|----------|-------------|
| 第 1 步 | README（初稿）、architecture.md、dev-guide.md、database.md |
| 第 2 步 | api-guide.md（user）、faq.md |
| 第 3 步 | api-guide.md（gateway） |
| 第 4 步 | api-guide.md（course） |
| 第 5 步 | api-guide.md（trade） |
| 第 6 步 | api-guide.md（ai）、ai-agent-design.md |
| 第 7 步 | README（定稿）、deploy-guide.md、interview-prep.md、CHANGELOG（汇总） |

### 6. 构建验证

运行 `mvn clean install -DskipTests`，确认 BUILD SUCCESS。如果失败，修复后重新运行。

## 完成标准

以上 6 项全部完成后，向用户报告：

```
✅ 第 {N} 步完成检查：
- [x] API 文档已更新
- [x] FAQ 已更新
- [x] CHANGELOG 已更新
- [x] STEP-{N}-summary.md 已创建
- [x] DOCUMENTATION.md 状态已更新
- [x] 构建验证通过
```
