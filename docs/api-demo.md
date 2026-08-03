# 新增接口联调示例

以下命令默认后端位于 `http://127.0.0.1:8080/api`。

## 健康检查

```bash
curl --noproxy '*' http://127.0.0.1:8080/api/system/health
```

## 案例循证问答

```bash
curl --noproxy '*' \
  -H 'Content-Type: application/json' \
  -d '{"question":"古树出现枝叶稀疏和土壤板结怎么办？","limit":3}' \
  http://127.0.0.1:8080/api/assistant/ask
```

响应中的 `answerMode` 为 `CASE_RAG`，`sourceCases` 和 `evidence` 是可展示的来源依据。

## 文字健康初筛

```bash
curl --noproxy '*' \
  -H 'Content-Type: application/json' \
  -d '{"treeSpecies":"侧柏","symptoms":"枝叶稀疏、叶片发黄，根系区土壤板结"}' \
  http://127.0.0.1:8080/api/ai/diagnosis/text
```

## 图片与文字联合初筛

```bash
curl --noproxy '*' \
  -F 'image=@/你的路径/tree.jpg' \
  -F 'treeSpecies=侧柏' \
  -F 'symptoms=叶片发黄，枝叶稀疏' \
  -F 'location=城市公园' \
  http://127.0.0.1:8080/api/ai/diagnosis
```

没有配置 `SILICONFLOW_API_KEY` 时仍会返回规则结果，但 `warnings` 会明确说明图片未被模型解析。

## 图谱和案例知识检索

```bash
curl --noproxy '*' http://127.0.0.1:8080/api/graph/global
curl --noproxy '*' --get --data-urlencode 'keyword=土壤板结' \
  http://127.0.0.1:8080/api/graph/knowledge-search
```

## 养护趋势

```bash
curl --noproxy '*' http://127.0.0.1:8080/api/cases/1/monitoring
```

## 管理端新增巡查记录

先登录，从响应的 `data.token` 取出 Token：

```bash
curl --noproxy '*' \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' \
  http://127.0.0.1:8080/api/admin/auth/login
```

再提交记录：

```bash
curl --noproxy '*' \
  -H 'Authorization: Bearer 替换为登录Token' \
  -H 'Content-Type: application/json' \
  -d '{"observedAt":"2026-08-03T09:00:00","healthScore":86,"growthStatus":"恢复稳定","riskLevel":"低","actionTaken":"继续季度巡查","operatorName":"巡查员"}' \
  http://127.0.0.1:8080/api/admin/cases/1/monitoring-records
```
