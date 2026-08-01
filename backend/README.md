# 融合多模态知识图谱的名木古树养护救治案例库平台后端

## 项目简介

本项目是“融合多模态知识图谱的名木古树养护救治案例库平台”的 Spring Boot 后端服务，面向名木古树养护救治案例的结构化管理、公开检索、图像资源管理、知识图谱展示与同步，以及大语言模型辅助字段抽取。

后端以 MySQL 作为案例主数据存储，使用 Neo4j 承载案例、树种、症状、原因、生境因素、养护措施、效果评估和图像资源之间的知识关系。系统提供管理端认证、案例维护、游客端案例浏览、图谱检索、批量同步、Excel 导入、图片上传预览和 DeepSeek/SiliconFlow 辅助抽取等接口。

## 技术栈

- Java 21
- Spring Boot 3.3.0
- Spring Web
- Spring Validation
- Spring Security + 自定义 Token
- MyBatis-Plus 3.5.7
- MySQL 8.x
- Neo4j / Spring Data Neo4j
- Knife4j OpenAPI 3
- Lombok
- Maven

## 核心功能

1. 管理员登录、退出、当前用户信息获取和后台 Token 校验。
2. 名木古树养护救治案例的新增、编辑、删除、状态维护、分页查询和详情查询。
3. 案例主信息、树木基础信息、生境信息、症状、衰弱原因、养护措施、效果评估、图像资源等结构化数据维护。
4. 游客端已审核案例列表、详情、图片和统计信息查询。
5. 图片上传、相对路径保存、图片元数据维护和公开预览。
6. Excel 案例主表模板下载与批量导入。
7. 文本、txt、docx、PDF等的案例辅助抽取。
8. SiliconFlow DeepSeek-V3.2 大语言模型接口调用，返回候选结构化字段供人工校核。
9. MySQL 案例数据同步到 Neo4j，生成案例知识图谱。
10. 单案例图谱、全局图谱和基于权重规则的案例知识检索。
11. Knife4j / Swagger 接口文档。

## 项目目录结构

```text
src/main/java/com/ancienttree/platform
├── SmartTeachingPlatformApplication.java   # Spring Boot 启动类，类名暂保留
├── common                                  # 统一返回、状态码、异常处理
├── config                                  # Web、Security、MyBatis-Plus、Swagger、上传、大模型配置
├── controller                              # REST 接口
├── dto                                     # 请求 DTO
├── entity                                  # MySQL 表实体
├── mapper                                  # MyBatis-Plus Mapper
├── runner                                  # 启动初始化逻辑
├── security                                # 登录用户与 Token 服务
├── service                                 # 业务服务接口
├── service/impl                            # 业务服务实现
├── util                                    # 工具类
└── vo                                      # 接口返回 VO

src/main/resources
└── application.yml                         # 应用配置

docs
├── admin-auth-access-control.md            # 管理员认证说明
├── admin-auth-schema.sql                   # 管理员认证表 SQL
└── backend-implementation-notes.md         # 后端实现说明

uploads                                      # 本地上传文件目录
```

## 运行环境

- JDK 21+
- Maven 3.5.3+
- MySQL 8.x
- Neo4j 5.x 或兼容版本
- Windows、macOS 或 Linux 均可运行

## 数据库配置说明

MySQL 配置位于 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/ancient_tree_case_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&nullCatalogMeansCurrent=true
    username: root
    password: 你的数据库密码
```

请确保本地已创建并初始化当前案例库所需表结构。管理员认证相关的 `sys_user`、`sys_role` 表会在启动时由 `DefaultAdminInitializer` 使用 `CREATE TABLE IF NOT EXISTS` 自动创建，并在缺少默认管理员时创建：

```text
username: admin
password: admin123
```

上线或正式演示前应修改默认管理员密码。

## Neo4j 配置说明

Neo4j 配置位于 `application.yml`：

```yaml
spring:
  neo4j:
    uri: ${NEO4J_URI:bolt://localhost:7687}
    authentication:
      username: ${NEO4J_USERNAME:neo4j}
      password: ${NEO4J_PASSWORD:123456789}
```

可以通过环境变量覆盖连接信息：

```powershell
$env:NEO4J_URI="bolt://localhost:7687"
$env:NEO4J_USERNAME="neo4j"
$env:NEO4J_PASSWORD="你的Neo4j密码"
```

图谱数据由管理端同步接口从 MySQL 结构化案例数据生成。批量同步接口只处理 `data_status=reviewed` 的已审核案例。

## 文件上传与图片访问说明

上传目录配置：

```yaml
file:
  upload:
    dir: ./uploads
```

案例图片上传接口会将文件保存到：

```text
uploads/cases/{caseCode}/{caseCode}_{yyyyMMddHHmmss}_{随机值}.{扩展名}
```

图片访问通过文件预览接口完成：

```text
GET /api/file/view?path=cases/{caseCode}/{fileName}
```

系统只返回相对路径和预览 URL，不向前端暴露服务器绝对路径。案例图片元数据保存在 `case_image` 表中，可关联案例、症状、原因、措施、效果、生境因素或树体部位。

## 大语言模型辅助抽取配置说明

辅助抽取使用 SiliconFlow Chat Completions 接口和 DeepSeek-V3.2 模型，配置如下：

```yaml
siliconflow:
  api-key: ${SILICONFLOW_API_KEY:}
  api-url: https://api.siliconflow.cn/v1/chat/completions
  model: deepseek-ai/DeepSeek-V3.2
```

建议通过环境变量设置 API Key：

```powershell
$env:SILICONFLOW_API_KEY="你的API Key"
```

辅助抽取支持直接提交文本，也支持上传 txt、docx 和 PDF。模型返回结果仅作为候选字段，必须由管理员人工校核后再保存入库。

## 启动步骤

1. 配置 MySQL，并确认 `ancient_tree_case_db` 可访问。
2. 配置 Neo4j，并确认 Bolt 地址、用户名和密码正确。
3. 如需使用辅助抽取，配置 `SILICONFLOW_API_KEY`。
4. 在项目根目录执行：

```bash
mvn spring-boot:run
```

也可以打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/smart-teaching-platform-1.0.0.jar
```

当前服务默认端口和上下文路径：

```text
http://localhost:8080/api
```

## Knife4j / Swagger 接口文档

启动后访问：

```text
http://localhost:8080/api/doc.html
```

接口文档由 Knife4j 根据 Controller 注解生成，包含游客端案例接口、管理端案例接口、认证接口、图谱接口、文件接口和辅助抽取接口。

## 主要接口模块说明

| 模块 | 接口前缀 | 说明 |
|---|---|---|
| 管理员认证 | `/api/admin/auth` | 登录、退出、当前管理员信息 |
| 游客端案例 | `/api/cases` | 已审核案例列表、详情、图片、统计 |
| 管理端案例 | `/api/admin/cases` | 案例新增、编辑、删除、状态维护、导入、同步 |
| 子表维护 | `/api/admin/cases/{caseId}` | 症状、原因、措施、效果、图片元数据维护 |
| 文件访问 | `/api/file` | 上传文件预览和下载 |
| 知识图谱 | `/api/graph` | 单案例图谱、全局图谱、知识检索 |
| 辅助抽取 | `/api/admin/cases/assist-extract` | 文本辅助抽取 |
| 文件辅助抽取 | `/api/admin/cases/assist-extract-file` | 文件解析后辅助抽取 |

后台接口 `/api/admin/**` 除登录外需要携带：

```text
Authorization: Bearer {token}
```

## 注意事项

1. 不要直接修改数据库字段含义，否则会影响实体映射、图谱同步和前端展示。
2. 游客端只展示 `data_status=reviewed` 的案例，草稿和待审核数据不会公开。
3. 图谱同步以 MySQL 结构化数据为来源，Neo4j 是图谱展示和检索视图。
4. 辅助抽取结果必须人工校核后入库，不能作为自动诊断结论。
5. 当前图片上传保存实际文件，图片元数据需要单独保存到 `case_image`。
6. 默认管理员仅用于本地初始化，正式环境应及时修改密码。