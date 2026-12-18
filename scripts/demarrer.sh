#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if docker compose version >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
  bash scripts/preparer.sh
  docker compose run --rm --no-deps console
else
  java scripts/MysqlLocal.java
fi
