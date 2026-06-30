# 第 4 步总结：课程服务（CRUD + ES 搜索 + 库存）

**完成日期：** 2026-06-30
**验证标准：** `mvn clean install -DskipTests` 成功

---

## 创建的文件

### edu-course 模块（15 个 Java 文件 + 1 个 POM + 1 个 yml）

| 目录 | 文件 | 用途 |
|------|------|------|
| 启动类 | `CourseApplication.java` | Spring Boot 启动类 |
| 配置 | `application.yml` | 端口 8082、数据源、Redis、RabbitMQ、ES、Nacos |
| entity | `Course.java` | 课程实体 |
| entity | `CourseChapter.java` | 课程章节实体 |
| mapper | `CourseMapper.java` | 课程 Mapper |
| mapper | `CourseChapterMapper.java` | 章节 Mapper |
| dto | `CoursePageQuery.java` | 分页查询参数 |
| dto | `CourseSaveDTO.java` | 课程保存 DTO（含章节） |
| vo | `CourseVO.java` | 课程视图（含章节列表） |
| vo | `CourseSearchVO.java` | ES 搜索结果（含高亮） |
| service | `CourseService.java` | 课程业务接口 |
| service/impl | `CourseServiceImpl.java` | 实现：CRUD + 库存扣减 + MQ 通知 |
| service | `CourseSearchService.java` | ES 搜索服务 |
| config | `ElasticsearchConfig.java` | RestHighLevelClient 配置 |
| config | `RabbitMQConfig.java` | 交换机 + 队列 + 绑定 |
| controller | `CourseController.java` | 10 个端点 |

---

## 踩坑记录

### 1. ES 7.x Response 没有 getStatus() 方法

**问题：** `e.getResponse().getStatus()` 编译失败

**原因：** ES 7.12.1 的 `Response` 类没有 `getStatus()` 方法

**解决：** 改为 `e.getResponse().getStatusLine().getStatusCode()`

### 2. ES RestHighLevelClient 已废弃警告

**问题：** 编译时出现 deprecation 警告

**原因：** ES 7.x 的 `RestHighLevelClient` 在新版本中已标记废弃

**解决：** 这是正常现象，ES 7.12.1 仍可正常使用，暂不处理

---

## 与 SPEC 的差异

- SPEC 中 `publishCourse` 需要调用 `courseSearchService.indexCourse()` 同步 ES 索引，已实现
- SPEC 中课程发布后发送 RabbitMQ 消息，已实现
- SPEC 中库存扣减使用 `@Lock` 注解 + Redisson 分布式锁，已实现

---

## 编译结果

```
[INFO] BUILD SUCCESS
[INFO] edu-common ......................................... SUCCESS
[INFO] edu-api ............................................ SUCCESS
[INFO] edu-course ......................................... SUCCESS
[INFO] Total time: 8.599 s
```

---

## 第 5 步注意事项

- 需要创建 `edu-trade` 的 Spring Boot 启动类
- 需要配置 Seata 分布式事务（@GlobalTransactional）
- 需要配置 XXL-Job 定时任务（超时订单取消）
- Order 实体、Mapper、Service、Controller
- 验证：下单 → Seata 回滚测试 → 超时取消
