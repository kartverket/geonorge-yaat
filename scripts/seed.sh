#!/usr/bin/env bash
# Seeds the local compose database from seed/seed.json. Safe to re-run.
# Requires the postgres service to be up and the app to have started once (Flyway creates the schema).
# Policy and data names in the json must be unique; rules refer to them by name and to metadata by id.
set -euo pipefail

cd "$(dirname "$0")/.."

{
  echo '\set ON_ERROR_STOP on'
  echo 'BEGIN;'
  echo 'CREATE TEMP TABLE seed AS SELECT $seed$'
  cat "${SEED_FILE:-seed/seed.json}"
  echo '$seed$::jsonb AS doc;'
  cat scripts/seed.sql
  echo 'COMMIT;'
} | docker compose exec -T postgres psql -U yaat -d yaat -q
echo "Seeded from ${SEED_FILE:-seed/seed.json}"
