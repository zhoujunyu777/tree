# 六个参考项目的分析与本项目取舍

本次只吸收产品思路和信息架构，没有复制参考仓库源代码，也没有引入第二套前端框架，避免与正在进行的小程序 UI 改版冲突。

| 参考项目 | 可借鉴点 | 本项目落地方式 |
|---|---|---|
| [Famous_and_Ancient_Trees](https://github.com/luck-twelve/Famous_and_Ancient_Trees) | 古树后台管理、档案维护 | 沿用并增强现有 Spring Boot 管理端，不再引入 Express/MySQL 双后端 |
| [WisdomTree](https://github.com/GouziAkuan/WisdomTree) | AI 识别、养护建议、小程序闭环 | 新增图片/文字健康初筛、相似案例与优先级养护计划 |
| [deep-forest](https://gitee.com/suwenxing1995/deep-forest) | 林业问答、RAG、Neo4j | 新增基于本地案例证据的问答，结果附来源和免责声明 |
| [Agriculture_KnowledgeGraph](https://github.com/shenlanyilang/Agriculture_KnowledgeGraph) | 实体关系查询和知识图谱问答 | 从症状、原因、措施、效果等结构化表实时生成图谱与检索结果 |
| [forestry-vue](https://github.com/7MEI/forestry-vue) | 数据跟踪、调查、监管流程 | 新增巡查记录、风险等级、复查时间与健康趋势 |
| [KwooVa](https://github.com/wl88120/KwooVa) | 农业多模态识别及处置建议 | 接入可配置视觉大模型，并提供无 Key 的可信降级路径 |

## 最终选择的三个答辩亮点

1. **多模态健康初筛**：来自 WisdomTree 与 KwooVa 的启发。图片模型可选，离线规则保证演示稳定。
2. **有证据的知识问答与图谱**：来自 deep-forest 与 AgriKG 的启发。每条答案展示来源案例，老师可追问依据。
3. **养护跟踪闭环**：来自 forestry-vue 的启发。把“发现问题—建议措施—执行巡查—效果趋势”串起来。

## 为什么没有直接合并六个项目

- 六个项目的技术栈包含 Express、Nest.js、Django、Spring Boot、Vue 和 uni-app，直接拼接会造成部署复杂、数据重复和演示不稳定。
- 当前项目已有 Spring Boot 和微信原生小程序，扩展现有领域模型能保持一个后端、一个接口规范和一份演示数据。
- 参考项目许可证各不相同；本次实现为独立代码，后续若要复制任何素材、模型权重或源码，必须再次核对对应许可证和模型使用条款。
