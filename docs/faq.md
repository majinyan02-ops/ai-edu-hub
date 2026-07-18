# 项目踩坑记录

> 记录开发过程中遇到的问题及解决方案，方便后续排查。

---

## 1. Redis 端口冲突：本地 Redis vs Docker Redis Stack

**日期**：2026-07-18

**现象**：
- `JSON.SET` 命令报错 `ERR unknown command`
- 向量数据无法写入 Redis
- Redisson 连接超时

**原因**：
Windows 本地安装了 Redis（没有 ReJSON 模块），Docker 也运行了 Redis Stack（有 ReJSON 模块）。两个 Redis 都监听 6379 端口，应用连接到了本地 Redis 而非 Docker Redis Stack。

```
localhost:6379 → Windows 本地 Redis（无 ReJSON）❌
0.0.0.0:6379  → Docker Redis Stack（有 ReJSON）✅
```

**解决方案**：
1. 停止 Windows 本地 Redis 服务：
```powershell
# 管理员权限执行
sc.exe stop Redis
sc.exe config Redis start= disabled   # 禁止开机自启
```
2. 确保 Docker Redis Stack 正常运行：
```bash
docker exec -i edu-hub-redis redis-cli MODULE LIST   # 应包含 search 模块
```
3. 所有 Redis 配置统一使用 `localhost:6379`

**相关配置**：
- `edu-ai/src/main/resources/application.yml` — `spring.data.redis` 和 `spring.ai.vector.redis`

---

## 2. RAG 向量索引未创建

**日期**：2026-07-18

**现象**：
- `FT.SEARCH` 报错 `ERR unknown command`
- 向量检索不工作

**原因**：
`SpringAiConfig.java` 中 `initializeSchema(false)` 禁用了自动创建索引，需要手动创建。

**解决方案**：
```bash
docker exec -i edu-hub-redis redis-cli "FT.CREATE" "course-embedding" "PREFIX" "1" "course:" "SCHEMA" "content" "TEXT" "embedding" "VECTOR" "HNSW" "6" "TYPE" "FLOAT32" "DIM" "1536" "DISTANCE_METRIC" "COSINE"
```

**相关文件**：
- `edu-ai/.../config/SpringAiConfig.java`

---

## 3. DashScope 回复截断（maxTokens 问题）

**日期**：2026-07-17

**现象**：
- AI 回复在中间断掉，内容不完整
- YAML 配置 `max-tokens: 4096` 不生效

**原因**：
Spring AI Alibaba 的 DashScope 适配器不识别 `spring.ai.dashscope.chat.options.max-tokens` 配置路径。需要通过 Java 代码设置。

**解决方案**：
在 `SpringAiConfig.java` 中使用 `DashScopeChatOptions` 设置：
```java
return ChatClient.builder(chatModel)
        .defaultOptions(DashScopeChatOptions.builder()
                .withModel("qwen-turbo")
                .withMaxTokens(4096)
                .build())
        ...
```

**相关文件**：
- `edu-ai/.../config/SpringAiConfig.java`

---

## 4. Feign 返回类型不匹配（R<CourseDTO> vs CourseDTO）

**日期**：2026-07-18

**现象**：
- 编译报错：`R<CourseDTO> 无法转换为 CourseDTO`

**原因**：
`CourseClient.getCourseById()` 返回 `R<CourseDTO>`，但代码直接赋值给 `CourseDTO`。

**解决方案**：
```java
// 改前
CourseDTO course = courseClient.getCourseById(courseId);

// 改后
var res = courseClient.getCourseById(courseId);
CourseDTO course = res != null ? res.getData() : null;
```

**涉及文件**：
- `edu-ai/.../tools/CourseTools.java`
- `edu-ai/.../tools/OrderTools.java`
- `edu-ai/.../runner/CourseEmbeddingRunner.java`

---

## 5. Gateway 路由未配置 AI 服务

**日期**：2026-07-16

**现象**：
- 前端调用 `/chat` 接口返回 404

**原因**：
Gateway `application.yml` 中未配置 ai-service 的路由规则。

**解决方案**：
在 `edu-gateway/.../application.yml` 添加：
```yaml
- id: ai-service
  uri: lb://ai-service
  predicates:
    - Path=/chat/**,/sessions/**
```

---

## 6. 前端 AI 悬浮窗显示双回复框

**日期**：2026-07-16

**现象**：
- 发送消息后出现两个 AI 回复框

**原因**：
`AiAssistant.vue` 中 `sendMessage` 在发送时预先创建了空的 assistant 消息，同时模板中 `v-if="loading"` 的打字动画也在显示，导致两个 AI 元素同时出现。

**解决方案**：
不在数组中预先添加空消息，等收到第一个 SSE 数据块时才创建 AI 消息并关闭 loading 动画。

**相关文件**：
- `ai-edu-hub-web/.../components/AiAssistant.vue`

---

## 7. SSE 流式回复中间丢数据/乱码

**日期**：2026-07-18

**现象**：
- AI 回复文字中间缺失，如 "从入门到精通" 变成 "从99元"
- 回复中夹杂 JSON 残留文本

**原因**：
`reader.read()` 返回的数据块可能在 JSON 事件中间截断。原代码直接 `chunk.split('\n')` 后 JSON.parse，截断的 JSON 解析失败，catch 块把原始 JSON 文本当内容追加 → 乱码 + 丢数据。

**解决方案**：
```javascript
// 修复前（有问题）
const chunk = decoder.decode(value)
const lines = chunk.split('\n')
for (const line of lines) {
  if (line.startsWith('data:')) {
    const event = JSON.parse(data)  // 截断的 JSON 会失败
    content += event.eventData
  }
}

// 修复后（正确）
let sseBuffer = ''
while (true) {
  const { done, value } = await reader.read()
  if (done) break

  sseBuffer += decoder.decode(value, { stream: true })

  // 按 \n\n 分割完整 SSE 事件（SSE 标准分隔符）
  const events = sseBuffer.split('\n\n')
  sseBuffer = events.pop()  // 不完整的留在 buffer 等下次拼接

  for (const event of events) {
    // 只处理完整事件，JSON.parse 不会失败
    const parsed = JSON.parse(data)
    content += parsed.eventData
  }
}
```

**关键点**：
1. `decoder.decode(value, { stream: true })` — 流式解码，处理多字节字符边界
2. `sseBuffer` 跨 chunk 缓冲 — 不完整数据等下次拼接
3. `\n\n` 分割 — SSE 标准事件分隔符
4. catch 块不再追加原始数据 — 避免乱码

**相关文件**：
- `ai-edu-hub-web/.../components/AiAssistant.vue`

---

## 8. DashScopeChatOptions 不支持 maxTokens 配置

**日期**：2026-07-18

**现象**：
- `spring.ai.dashscope.chat.options.maxTokens` 配置不生效
- `DashScopeChatOptions.builder().withMaxTokens()` 编译报错（方法不存在）
- YAML 配置报 `No setter found for property: max-tokens`

**原因**：
`com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions` 类没有 `maxTokens` 字段，无法通过配置或代码设置。

**解决方案**：
换用输出上限更高的模型。`qwen-plus` 默认最大输出 **8192 tokens**，`qwen-turbo` 只有 **1500 tokens**。

```yaml
spring.ai.dashscope.chat.options.model: qwen-plus
```

**模型输出上限对比**：
| 模型 | 默认 maxTokens | 价格 |
|------|---------------|------|
| qwen-turbo | 1500 | 便宜 |
| qwen-plus | 8192 | 中等 |
| qwen-max | 8192 | 较贵 |

**相关文件**：
- `edu-ai/.../resources/application.yml`
