# GitHub Repository Service

一个基于 Spring Boot 的 RESTful API 服务，用于获取和缓存 GitHub 仓库信息。

## 项目简介

该项目通过调用 GitHub API 获取指定仓库的详细信息，并将结果缓存到 MySQL 数据库中，以提高后续查询性能和减少对 GitHub API 的调用频率。

## 主要功能

- 🔍 **获取 GitHub 仓库信息**：通过仓库所有者和仓库名获取详细信息
- 💾 **数据库缓存**：将获取的仓库信息缓存到 MySQL，避免重复调用 GitHub API
- 📝 **API 文档**：集成 Swagger UI，提供交互式 API 文档
- 🔄 **数据库迁移**：使用 Flyway 管理数据库版本
- ✅ **完整测试**：包含 E2E 测试用例

## 技术栈

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - 数据持久化
- **MySQL** - 数据库
- **Flyway** - 数据库迁移工具
- **Lombok** - 简化代码
- **SpringDoc OpenAPI 3** - API 文档（Swagger）
- **RestTemplate** - HTTP 客户端
- **REST Assured** - API 测试

## 项目结构

```
github-repo-service/
├── src/
│   ├── main/
│   │   ├── java/com/github/repo/
│   │   │   ├── config/              # 配置类
│   │   │   ├── controller/          # REST 控制器
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   ├── exception/           # 异常处理
│   │   │   ├── model/               # 实体类
│   │   │   ├── repository/          # 数据访问层
│   │   │   ├── service/             # 业务逻辑层
│   │   │   └── GithubRepoServiceApplication.java
│   │   └── resources/
│   │       └── application.yml      # 配置文件
│   └── test/                        # 测试代码
└── pom.xml
```

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 安装步骤

1. **克隆项目**
```bash
git clone <your-repo-url>
cd github-repo-service
```

2. **创建数据库**
```sql
在db/migration中的V1__Create_repository_table.sql
```

3. **配置数据库连接**

编辑 `src/main/resources/application.yml`，修改数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/github_repo_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

4. **运行应用**
```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动

## API 使用说明

### 获取仓库信息

**请求**
```http
GET /repositories/{owner}/{repository-name}
```

**参数**
- `owner`: GitHub 仓库所有者用户名
- `repository-name`: 仓库名称

**示例**
```bash
curl http://localhost:8080/repositories/octocat/Hello-World
```

**响应**
```json
{
  "fullName": "octocat/Hello-World",
  "description": "My first repository on GitHub!",
  "cloneUrl": "https://github.com/octocat/Hello-World.git",
  "stars": 3343,
  "createdAt": "2011-01-26T19:01:12"
}
```

### Swagger API 文档

启动应用后，访问以下地址查看交互式 API 文档：

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs (JSON): http://localhost:8080/api-docs

## 数据库设计

### repository 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| owner | VARCHAR | 仓库所有者 |
| repo_name | VARCHAR | 仓库名称 |
| full_name | VARCHAR | 完整名称（owner/repo_name） |
| description | TEXT | 仓库描述 |
| clone_url | VARCHAR | Git 克隆地址 |
| stars | INT | 星标数 |
| created_at | DATETIME | 仓库创建时间 |
| cached_at | DATETIME | 缓存时间 |

## 运行测试

```bash
# 运行所有测试
mvn test

# 运行 E2E 测试
mvn test -Dtest=RepositoryControllerE2ETest
```

## 配置说明

主要配置项（`application.yml`）：

```yaml
# 服务器端口
server:
  port: 8080

# GitHub API 地址
github:
  api:
    url: https://api.github.com/repos

# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/github_repo_db
    username: root
    password: 123456
```

## 工作流程

1. 客户端请求获取指定仓库信息
2. 服务首先查询数据库缓存
3. 如果缓存存在，直接返回缓存数据
4. 如果缓存不存在：
   - 调用 GitHub API 获取最新数据
   - 保存到数据库
   - 返回给客户端

## 错误处理

| HTTP 状态码 | 说明 |
|------------|------|
| 200 | 成功获取仓库信息 |
| 404 | 仓库不存在 |
| 500 | 服务器内部错误 |

## 后续优化建议

- [ ] 添加缓存过期机制（定期更新缓存数据）
- [ ] 实现 GitHub API 访问令牌配置（提高 API 限额）
- [ ] 添加 Redis 缓存层
- [ ] 实现批量查询接口
- [ ] 添加更多仓库信息字段（贡献者、语言、分支等）
- [ ] 实现分页查询历史记录

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提 Issue 或 Pull Request。
