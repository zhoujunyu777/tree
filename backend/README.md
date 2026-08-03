# 名木古树养护救治案例库后端

Java 21 + Spring Boot 3.3 后端，默认以 H2 文件数据库运行，无需额外安装 MySQL 或 Neo4j。

## 技术组成

- Spring Web、Validation、Security + 自定义管理员 Token
- MyBatis-Plus + H2（MySQL 兼容模式）
- 关系数据实时图谱视图；保留可选 Neo4j 相关代码
- Knife4j / OpenAPI
- SiliconFlow Chat Completions（可选）
- JUnit 5 + MockMvc 集成测试

## 主要接口

| 能力 | 接口 |
|---|---|
| 健康检查 | `GET /api/system/health` |
| 公开案例 | `GET /api/cases`、`GET /api/cases/{id}` |
| 统计信息 | `GET /api/cases/stats` |
| 案例图谱 | `GET /api/graph/global`、`GET /api/graph/case/{id}` |
| 知识检索 | `GET /api/graph/knowledge-search` |
| 案例循证问答 | `POST /api/assistant/ask` |
| AI 健康初筛 | `POST /api/ai/diagnosis`、`POST /api/ai/diagnosis/text` |
| 养护趋势 | `GET /api/cases/{id}/monitoring` |
| 管理端巡查 | `/api/admin/cases/{id}/monitoring-records` |
| 管理员认证 | `/api/admin/auth` |

完整交互文档：服务启动后访问 <http://localhost:8080/api/doc.html>。

## 启动与测试

在仓库根目录执行：

```bash
./mvnw.sh clean test
./mvnw.sh spring-boot:run
```

也可一键容器化启动：

```bash
docker compose up --build
```

默认账号仅供本地演示：

```text
username: admin
password: admin123
```

`/api/admin/**`（登录接口除外）需要请求头：

```text
Authorization: Bearer {token}
```

## 配置

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:h2:file:./data/ancient_tree_db...` | H2 数据文件 |
| `FILE_UPLOAD_DIR` | `./uploads` | 上传文件目录 |
| `SILICONFLOW_API_KEY` | 空 | 图片模型及辅助抽取 Key |
| `SILICONFLOW_VISION_MODEL` | `Qwen/Qwen2.5-VL-72B-Instruct` | 视觉模型 |
| `AI_DIAGNOSIS_FALLBACK_ENABLED` | `true` | 外部模型失败时启用离线分析 |

没有配置 API Key 时，文字诊断、案例匹配、知识问答和趋势分析均可正常运行。上传图片时会明确提示图片未被模型解析，不会伪装成真实视觉识别结果。

## 数据与安全提示

- `init-data.sql` 以幂等方式创建表和演示数据，重复启动不会重复插入。
- 演示数据包含 3 个案例，以及案例 1 的 3 次巡查记录。
- 正式上线前必须修改默认管理员密码、关闭 H2 Console，并把 API Key 放在环境变量或密钥服务中。
- AI 结果是辅助筛查，不替代林业、植保和树体结构安全鉴定。
