#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose exec -T mysql sh -c 'MYSQL_PWD="$LECTEUR_PASSWORD" mysql -ulecteur --default-character-set=utf8mb4 --table' < sql/controles.sql
