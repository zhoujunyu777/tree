#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
POM_FILE="$PROJECT_ROOT/backend/pom.xml"
MAVEN_VERSION="3.9.9"
LOCAL_MAVEN_HOME="$PROJECT_ROOT/.tools/apache-maven-$MAVEN_VERSION"

if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
  JAVA_BIN="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1; then
  JAVA_BIN="$(command -v java)"
else
  echo "未找到 Java。请安装 JDK 21，或设置 JAVA_HOME。" >&2
  exit 1
fi

JAVA_VERSION="$($JAVA_BIN -version 2>&1 | head -n 1)"
if [[ ! "$JAVA_VERSION" =~ \"21([\._]) ]]; then
  echo "当前 Java 不是 21：$JAVA_VERSION" >&2
  echo "本项目固定使用 JDK 21；也可以直接执行 docker compose up --build。" >&2
  exit 1
fi

if [[ -n "${MAVEN_HOME:-}" && -x "$MAVEN_HOME/bin/mvn" ]]; then
  MAVEN_BIN="$MAVEN_HOME/bin/mvn"
elif command -v mvn >/dev/null 2>&1; then
  MAVEN_BIN="$(command -v mvn)"
else
  MAVEN_BIN="$LOCAL_MAVEN_HOME/bin/mvn"
  if [[ ! -x "$MAVEN_BIN" ]]; then
    ARCHIVE_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.tar.gz"
    ARCHIVE_FILE="$PROJECT_ROOT/.tools/apache-maven-$MAVEN_VERSION-bin.tar.gz"
    mkdir -p "$PROJECT_ROOT/.tools"
    echo "未检测到 Maven，正在下载 Maven $MAVEN_VERSION……"
    if command -v curl >/dev/null 2>&1; then
      curl --fail --location --output "$ARCHIVE_FILE" "$ARCHIVE_URL"
    elif command -v wget >/dev/null 2>&1; then
      wget --output-document="$ARCHIVE_FILE" "$ARCHIVE_URL"
    else
      echo "请先安装 Maven，或安装 curl/wget 以便自动下载。" >&2
      exit 1
    fi
    tar -xzf "$ARCHIVE_FILE" -C "$PROJECT_ROOT/.tools"
  fi
fi

export MAVEN_OPTS="${MAVEN_OPTS:--Xmx1024m}"
exec "$MAVEN_BIN" -f "$POM_FILE" "$@"
