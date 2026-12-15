#!/usr/bin/env bash
# Local MySQL initialization helper for macOS / Linux / Git Bash.
# Reads DB_HOST / DB_PORT / DB_USERNAME / DB_PASSWORD from environment or ../.env.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

if [ -f "$PROJECT_ROOT/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "$PROJECT_ROOT/.env"
  set +a
fi

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-3306}"
DB_USERNAME="${DB_USERNAME:-root}"
DB_PASSWORD="${DB_PASSWORD:-}"

if [ -z "$DB_PASSWORD" ]; then
  read -r -s -p "Enter local MySQL password for user '$DB_USERNAME': " DB_PASSWORD
  echo ""
fi

export MYSQL_PWD="$DB_PASSWORD"
trap 'unset MYSQL_PWD' EXIT

echo "Initializing database on ${DB_HOST}:${DB_PORT} as ${DB_USERNAME}..."
mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USERNAME" --default-character-set=utf8mb4 < "$SCRIPT_DIR/init.sql"
mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USERNAME" --default-character-set=utf8mb4 < "$SCRIPT_DIR/ecdict.sql"
echo "Database 'vocab' and all 5 tables initialized successfully."
