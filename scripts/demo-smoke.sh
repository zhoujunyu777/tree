#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${1:-http://127.0.0.1:8080/api}"
CURL=(curl --noproxy '*' --fail --silent --show-error --max-time 15)

check_contains() {
  local name="$1"
  local expected="$2"
  local body="$3"
  if [[ "$body" != *"$expected"* ]]; then
    echo "[失败] $name：响应中缺少 $expected" >&2
    echo "$body" >&2
    exit 1
  fi
  echo "[通过] $name"
}

health="$("${CURL[@]}" "$BASE_URL/system/health")"
check_contains "服务与数据库健康" '"status":"UP"' "$health"

graph="$("${CURL[@]}" "$BASE_URL/graph/global")"
check_contains "案例知识图谱" '土壤板结' "$graph"

assistant="$("${CURL[@]}" -H 'Content-Type: application/json' \
  -d '{"question":"古树出现枝叶稀疏和土壤板结怎么办？","limit":3}' \
  "$BASE_URL/assistant/ask")"
check_contains "案例循证问答" 'CASE_RAG' "$assistant"

diagnosis="$("${CURL[@]}" -H 'Content-Type: application/json' \
  -d '{"treeSpecies":"侧柏","symptoms":"枝叶稀疏、叶片发黄，根系区土壤板结"}' \
  "$BASE_URL/ai/diagnosis/text")"
check_contains "AI健康初筛（可离线）" 'analysisMode' "$diagnosis"

trend="$("${CURL[@]}" "$BASE_URL/cases/1/monitoring")"
check_contains "养护健康趋势" '"scoreChange":30' "$trend"

echo "演示接口巡检全部通过：$BASE_URL"
