#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  echo "Установи Java 21"; exit 1
fi
GRADLE_VERSION=9.2.1
if ! command -v gradle >/dev/null 2>&1; then
  echo "Нужен Gradle ${GRADLE_VERSION}. Установи Gradle и повтори запуск."
  exit 1
fi
gradle --no-daemon clean build
echo "Готовый JAR: build/libs/"
