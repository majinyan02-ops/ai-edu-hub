# 开发环境搭建指南

本文档帮助你在本地搭建 ai-edu-hub 的完整开发环境。

---

## 1. 必需软件清单

| 软件 | 版本 | 说明 | 下载地址 |
|------|------|------|----------|
| JDK | 17+ | 推荐 Eclipse Temurin / Amazon Corretto | [adoptium.net](https://adoptium.net) |
| Maven | 3.9+ | 构建工具 | [maven.apache.org](https://maven.apache.org) |
| MySQL | 8.0 | 关系型数据库 | [mysql.com](https://dev.mysql.com/downloads) |
| Redis Stack | 7.x | 缓存 + 向量搜索 | [redis.io](https://redis.io/download) |
| Elasticsearch | 7.12.1 | 全文搜索引擎 | [elastic.co](https://www.elastic.co/downloads/elasticsearch) |
| RabbitMQ | 3.x | 消息队列 | [rabbitmq.com](https://www.rabbitmq.com/download.html) |
| Nacos | 2.3.x | 注册中心 + 配置中心 | [nacos.io](https://nacos.io/download) |
| Seata Server | 1.5.1 | 分布式事务协调器 | [seata.io](https://seata.io/zh-cn/blog/download.html) |
| XXL-Job Admin | 2.3.1 | 分布式任务调度 | [github.com/xuxueli/xxl-job](https://github.com/xuxueli/xxl-job) |
| Git | 2.x | 版本控制 | [git-scm.com](https://git-scm.com) |
| IDE | - | 推荐 IntelliJ IDEA 2023+ | [jetbrains.com/idea](https://www.jetbrains.com/idea) |

---

## 2. Docker Compose 一键启动（推荐）

### 2.1 docker-compose.yml

创建 `docs/docker-compose.yml`：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: edu-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: edu_hub
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ../sql/init.sql:/docker-entrypoint-initdb.d/init.sql
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci

  redis:
    image: redis/redis-stack:7.2.0-v10
    container_name: edu-redis
    ports:
      - "6379:6379"
      - "8001:8001"  # RedisInsight
    volumes:
      - redis-data:/data

  elasticsearch:
    image: elasticsearch:7.12.1
    container_name: edu-es
    environment:
      - discovery.type=single-node
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
    ports:
      - "9200:9200"
      - "9300:9300"
    volumes:
      - es-data:/usr/share/elasticsearch/data

  rabbitmq:
    image: rabbitmq:3-management
    container_name: edu-rabbitmq
    environment:
      RABBITMQ_DEFAULT_USER: admin
      RABBITMQ_DEFAULT_PASS: admin123
    ports:
      - "5672:5672"
      - "15672:15672"  # 管理控制台
    volumes:
      - rabbitmq-data:/var/lib/rabbitmq

  nacos:
    image: nacos/nacos-server:v2.3.1
    container_name: edu-nacos
    environment:
      - MODE=standalone
      - PREFER_HOST_MODE=hostname
    ports:
      - "8848:8848"
      - "9848:9848"
    volumes:
      - nacos-data:/home/nacos/data

  seata:
    image: seataio/seata-server:1.5.1
    container_name: edu-seata
    environment:
      - SEATA_PORT=8091
      - STORE_MODE=file
    ports:
      - "8091:8091"
    volumes:
      - seata-data:/seata-server

  xxl-job:
    image: xuxueli/xxl-job-admin:2.3.1
    container_name: edu-xxl-job
    environment:
      PARAMS: "--spring.datasource.url=jdbc:mysql://mysql:3306/xxl_job?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&serverTimezone=Asia/Shanghai
               --spring.datasource.username=root
               --spring.datasource.password=root123"
    ports:
      - "8088:8080"
    depends_on:
      - mysql

volumes:
  mysql-data:
  redis-data:
  es-data:
  rabbitmq-data:
  nacos-data:
  seata-data:
```

### 2.2 启动步骤

```bash
# 1. 启动所有基础设施
docker-compose -f docs/docker-compose.yml up -d

# 2. 检查服务状态
docker-compose -f docs/docker-compose.yml ps

# 3. 验证各组件
# MySQL
mysql -h 127.0.0.1 -u root -proot123 -e "SELECT 1"

# Redis
redis-cli ping

# Elasticsearch
curl http://localhost:9200

# RabbitMQ 管理控制台
open http://localhost:15672  # admin/admin123

# Nacos 控制台
open http://localhost:8848/nacos  # nacos/nacos

# XXL-Job 控制台
open http://localhost:8088/xxl-job-admin  # admin/123456
```

---

## 3. 手动安装（各平台）

### 3.1 Windows

```powershell
# JDK 17
winget install EclipseAdoptium.Temurin.17.JDK

# Maven
winget install Apache.Maven.3

# MySQL 8.0
winget install Oracle.MySQL.8.0

# Redis
# 推荐使用 Docker 或下载 Windows 版 Redis Stack
# https://redis.io/download

# Elasticsearch
# 下载 ZIP 包解压后运行 bin/elasticsearch.bat

# RabbitMQ
# 需要先安装 Erlang，再安装 RabbitMQ
# https://www.rabbitmq.com/install-windows.html
```

### 3.2 macOS

```bash
# JDK 17
brew install openjdk@17

# Maven
brew install maven

# MySQL
brew install mysql@8.0
brew services start mysql@8.0

# Redis
brew install redis
brew services start redis

# Elasticsearch
brew install elasticsearch@7
brew services start elasticsearch@7

# RabbitMQ
brew install rabbitmq
brew services start rabbitmq
```

### 3.3 Linux (Ubuntu/Debian)

```bash
# JDK 17
sudo apt update
sudo apt install openjdk-17-jdk

# Maven
sudo apt install maven

# MySQL
sudo apt install mysql-server-8.0

# Redis
sudo apt install redis-server

# 其他组件建议使用 Docker
```

---

## 4. 项目初始化

### 4.1 克隆项目

```bash
git clone <repo-url>
cd ai-edu-hub
```

### 4.2 初始化数据库

```bash
# 方式一：使用 SQL 文件
mysql -h 127.0.0.1 -u root -p < sql/init.sql

# 方式二：Docker
docker exec -i edu-mysql mysql -u root -proot123 edu_hub < sql/init.sql
```

### 4.3 配置环境变量

创建各模块的 `application.yml` 或使用环境变量：

```bash
# 必需的环墶变量
export DASHSCOPE_API_KEY=your-api-key-here
export MYSQL_PASSWORD=root123
export REDIS_PASSWORD=
export RABBITMQ_PASSWORD=admin123
```

### 4.4 编译项目

```bash
# 编译全部模块
mvn clean install -DskipTests

# 仅编译指定模块
mvn clean install -pl edu-common -DskipTests
```

---

## 5. 启动顺序

**必须按以下顺序启动服务：**

```
1. 基础设施（Docker Compose）
   └── MySQL, Redis, ES, RabbitMQ, Nacos, Seata, XXL-Job

2. edu-user     (:8081)  ← 最先启动（其他服务可能依赖用户信息）
3. edu-course   (:8082)  ← 第 2 个（交易和 AI 依赖课程服务）
4. edu-trade    (:8083)  ← 第 3 个（AI 服务可能调用下单）
5. edu-ai       (:8084)  ← 第 4 个（依赖课程和交易服务）
6. edu-gateway  (:8080)  ← 最后启动（网关需要路由到所有服务）
```

### 启动命令

```bash
# 方式一：Maven 插件
cd edu-user && mvn spring-boot:run &
cd edu-course && mvn spring-boot:run &
cd edu-trade && mvn spring-boot:run &
cd edu-ai && mvn spring-boot:run &
cd edu-gateway && mvn spring-boot:run &

# 方式二：JAR 包
cd edu-user && java -jar target/edu-user-1.0.0.jar &
# ... 依此类推

# 方式三：IDE
# 在 IntelliJ IDEA 中依次启动各模块的 Application 类
```

---

## 6. 端口分配

| 服务 | 端口 | 说明 |
|------|------|------|
| Gateway | 8080 | 系统唯一入口 |
| User Service | 8081 | 用户服务 |
| Course Service | 8082 | 课程服务 |
| Trade Service | 8083 | 交易服务 |
| AI Service | 8084 | AI 对话服务 |
| MySQL | 3306 | 数据库 |
| Redis | 6379 | 缓存/向量 |
| Elasticsearch | 9200 | 搜索引擎 |
| RabbitMQ | 5672 (15672) | 消息队列 (管理控制台) |
| Nacos | 8848 | 注册中心 |
| Seata | 8091 | 分布式事务 |
| XXL-Job | 8088 | 任务调度控制台 |

---

## 7. 验证环境

### 7.1 健康检查脚本

```bash
#!/bin/bash
# check-env.sh

echo "=== 检查基础设施 ==="

echo -n "MySQL: "
mysql -h 127.0.0.1 -u root -proot123 -e "SELECT 1" 2>/dev/null && echo "✅" || echo "❌"

echo -n "Redis: "
redis-cli ping 2>/dev/null | grep -q PONG && echo "✅" || echo "❌"

echo -n "Elasticsearch: "
curl -s http://localhost:9200 2>/dev/null | grep -q "cluster_name" && echo "✅" || echo "❌"

echo -n "RabbitMQ: "
curl -s -u admin:admin123 http://localhost:15672/api/overview 2>/dev/null | grep -q "object_totals" && echo "✅" || echo "❌"

echo -n "Nacos: "
curl -s http://localhost:8848/nacos/v1/console/health/readiness 2>/dev/null | grep -q "ok" && echo "✅" || echo "❌"

echo ""

echo "=== 检查微服务 ==="

echo -n "Gateway (8080): "
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/error 2>/dev/null | grep -q "401\|404" && echo "✅" || echo "❌"

echo -n "User Service (8081): "
curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/users/login 2>/dev/null | grep -q "405\|200" && echo "✅" || echo "❌"

echo -n "Course Service (8082): "
curl -s -o /dev/null -w "%{http_code}" http://localhost:8082/courses 2>/dev/null | grep -q "200" && echo "✅" || echo "❌"

echo ""
echo "=== 验证完成 ==="
```

### 7.2 端到端验证

```bash
# 1. 注册用户
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456","nickname":"测试用户"}'

# 2. 登录获取 Token
TOKEN=$(curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}' \
  | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo "Token: $TOKEN"

# 3. 查询课程列表
curl http://localhost:8080/courses

# 4. 搜索课程
curl "http://localhost:8080/courses/search?keyword=Java"

# 5. 预下单
curl -X POST http://localhost:8080/orders/pre-place \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"courseId":1}'

# 6. 确认下单
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"courseId":1}'

# 7. AI 对话（SSE 流式）
curl -N -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"推荐我学Java"}'
```

---

## 8. 常用命令

```bash
# 编译
mvn clean install -DskipTests          # 全量编译跳过测试
mvn clean install -pl edu-common       # 仅编译指定模块
mvn test                               # 运行测试

# 依赖
mvn dependency:tree                    # 查看依赖树
mvn versions:display-dependency-updates # 检查依赖更新

# 打包
mvn clean package -DskipTests          # 打包（跳过测试）
mvn clean package -Pprod               # 生产环境打包

# 代码检查（需配置插件）
mvn checkstyle:check
mvn spotbugs:check
```

---

## 9. IDE 配置

### IntelliJ IDEA

1. **安装插件**：Lombok、MyBatisX、Spring Boot Assistant、Maven Helper
2. **配置 JDK**：`File → Project Structure → SDK → JDK 17`
3. **配置 Maven**：`Settings → Maven → Maven home directory` 指向本地 Maven
4. **编码设置**：`Settings → Editor → File Encodings → UTF-8`
5. **启动配置**：为每个模块创建 `Application` 运行配置
6. **安装 Lombok**：`Settings → Build → Compiler → Annotation Processors → Enable`

### VS Code

1. 安装扩展：Extension Pack for Java、Spring Boot Extension Pack、Lombok
2. 配置 `settings.json`：
   ```json
   {
     "java.configuration.runtimes": [
       {
         "name": "JavaSE-17",
         "path": "/path/to/jdk-17"
       }
     ]
   }
   ```

---

## 10. 常见问题

### MySQL 连接失败

```bash
# 检查 MySQL 是否启动
mysql -h 127.0.0.1 -u root -p

# Docker 方式进入容器
docker exec -it edu-mysql mysql -u root -proot123

# 检查端口
netstat -an | grep 3306
```

### Nacos 无法连接

```bash
# 检查 Nacos 是否启动
curl http://localhost:8848/nacos/v1/console/health/readiness

# 查看 Nacos 日志
docker logs edu-nacos
```

### Elasticsearch 启动失败

```bash
# 常见原因：vm.max_map_count 太小
# Linux 修复：
sudo sysctl -w vm.max_map_count=262144

# Docker 修复：
docker run ... --sysctl vm.max_map_count=262144

# 查看日志
docker logs edu-es
```

### 端口被占用

```bash
# Windows
netstat -ano | findstr :8080

# Mac/Linux
lsof -i :8080

# 杀死进程
kill -9 <PID>
```

---

## 下一步

环境搭建完成后，参考 [SPEC.md](../SPEC.md) 中的开发顺序开始编码。

> 遇到问题请先查看 [faq.md](faq.md)，或在项目中提 Issue。