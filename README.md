# 名木古树智慧养护小程序

这是一个“微信小程序 + Spring Boot”项目，围绕名木古树案例检索、知识图谱、AI 健康初筛和养护跟踪形成完整演示闭环。

## 答辩版新增能力

- 案例知识图谱：没有部署 Neo4j 也能从 H2 结构化案例实时生成图谱。
- 案例循证问答：回答会返回来源案例、命中原因和养护措施，避免无依据生成。
- 多模态健康初筛：配置 SiliconFlow Key 后支持图片分析；没有 Key 时自动使用离线规则与案例推荐，演示不会中断。
- 养护跟踪闭环：保存巡查记录，展示健康分数、风险分布和复查时间。示例案例包含 `52 → 68 → 82` 的恢复趋势。
- 管理端：管理员登录、案例维护、辅助抽取、Excel 导入、巡查记录录入等原有能力继续保留。

## 项目结构

```text
tree-main/
├── pages/                  微信小程序页面
├── utils/api.js            小程序统一接口层
├── backend/                Java 21 / Spring Boot 3.3 后端
├── docker-compose.yml      一键启动后端
├── scripts/demo-smoke.sh   演示接口自动巡检
└── docs/                   API、参考项目分析与录屏脚本
```

## 最快启动方式（推荐）

安装 Docker Desktop 后，在项目根目录运行：

```bash
docker compose up --build
```

启动完成后访问：

- 健康检查：<http://localhost:8080/api/system/health>
- Knife4j 接口文档：<http://localhost:8080/api/doc.html>
- 默认管理员：`admin / admin123`（仅用于本地演示）

验证全部演示接口：

```bash
./scripts/demo-smoke.sh
```

## 本地 Java 启动

要求 JDK 21。根目录的脚本会使用系统 Maven，未安装 Maven 时会自动下载到已忽略的 `.tools/` 目录。

```bash
./mvnw.sh clean test
./mvnw.sh spring-boot:run
```

后端默认使用内嵌 H2 数据库，不需要安装 MySQL 或 Neo4j。本地 Java 运行的数据位于 `backend/data/`；Docker 运行使用 `ancient-tree-data` 和 `ancient-tree-uploads` 命名卷持久化。

## 可选：启用真实图片 AI 分析

复制环境变量示例并填写 SiliconFlow API Key：

```bash
cp .env.example .env
docker compose up --build
```

不配置 Key 时，`/api/ai/diagnosis` 仍会返回离线分析结果，并明确标记 `RULE_FALLBACK`，适合无网络答辩环境。

## 小程序联调

修改 `utils/config.js` 中的 `apiBaseUrl`。微信开发者工具本地调试可使用：

```text
http://127.0.0.1:8080/api
```

真机调试需要把地址改为同一局域网内电脑的 IP，并确保系统防火墙允许 8080 端口。正式发布时必须使用已备案的 HTTPS 域名，并在微信公众平台配置服务器域名。

`utils/api.js` 已提供 `askKnowledge`、`diagnoseTreeText`、`diagnoseTreeImage`、`getMonitoringTrend`、`createMonitoringRecord` 等函数，UI 同学可以直接绑定页面。

## 文档

- [参考项目分析与功能取舍](docs/reference-analysis.md)
- [答辩录屏脚本](docs/demo-script.md)
- [新增接口联调示例](docs/api-demo.md)
- [后端详细说明](backend/README.md)

> 诊断与问答仅用于巡查、教学和养护参考；用药、结构安全和濒危古树处置必须由专业人员现场复核。
