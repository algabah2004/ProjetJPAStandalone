#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -e .env ]]; then
  (umask 077
   for nom in MYSQL_ROOT_PASSWORD MYSQL_PASSWORD LECTEUR_PASSWORD; do
      valeur=$(od -An -N20 -tx1 /dev/urandom | tr -d " \n")
      echo "$nom=$valeur"
   done > .env)
fi
docker compose up -d --wait --wait-timeout 210 mysql
