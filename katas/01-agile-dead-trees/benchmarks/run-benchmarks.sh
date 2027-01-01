#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
KATA_DIR="${REPO_ROOT}/katas/01-agile-dead-trees"
PG_CONTAINER="kata01-bench-pg-$$"
PG_PORT=55432
APP_PORT=18080
APP_PID=""

cleanup() {
  if [[ -n "${APP_PID}" ]] && kill -0 "${APP_PID}" 2>/dev/null; then
    kill "${APP_PID}" 2>/dev/null || true
    wait "${APP_PID}" 2>/dev/null || true
  fi
  docker rm -f "${PG_CONTAINER}" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "=== Environment ==="
echo "Date: $(date -u '+%Y-%m-%dT%H:%M:%SZ')"
echo "CPUs: $(nproc)"
free -h | head -n 2
java -version 2>&1 | head -n 1

echo "=== Building Quarkus fast-jar ==="
mvn -B -f "${KATA_DIR}/pom.xml" package -DskipTests

echo "=== Starting PostgreSQL 18 on port ${PG_PORT} ==="
docker run -d --rm --name "${PG_CONTAINER}" \
  -e POSTGRES_DB=agile_dead_trees \
  -e POSTGRES_USER=agile_dead_trees \
  -e POSTGRES_PASSWORD=agile_dead_trees \
  -p "${PG_PORT}:5432" \
  postgres:18 >/dev/null

for _ in $(seq 1 30); do
  if docker exec "${PG_CONTAINER}" pg_isready -U agile_dead_trees -d agile_dead_trees >/dev/null 2>&1; then
    break
  fi
  sleep 1
done

echo "=== Starting Quarkus JVM (-Xmx512m) on port ${APP_PORT} ==="
java -Xmx512m \
  -Dquarkus.http.port="${APP_PORT}" \
  -Dquarkus.datasource.jdbc.url="jdbc:postgresql://localhost:${PG_PORT}/agile_dead_trees" \
  -Dquarkus.datasource.username=agile_dead_trees \
  -Dquarkus.datasource.password=agile_dead_trees \
  -jar "${KATA_DIR}/target/quarkus-app/quarkus-run.jar" \
  > "${KATA_DIR}/target/bench-app.log" 2>&1 &
APP_PID=$!

for _ in $(seq 1 30); do
  if curl -sf "http://localhost:${APP_PORT}/api/catalog/books" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done

if ! curl -sf "http://localhost:${APP_PORT}/api/catalog/books" >/dev/null 2>&1; then
  echo "Application failed to start. Log:"
  cat "${KATA_DIR}/target/bench-app.log"
  exit 1
fi

echo "=== Seeding 20 books and 50 beta subscribers ==="
BOOK_ID=""
for i in $(seq 1 20); do
  resp="$(curl -sf -X POST "http://localhost:${APP_PORT}/api/catalog/books" \
    -H "Content-Type: application/json" \
    -d "{\"title\":\"Book ${i}\",\"authorName\":\"Author ${i}\",\"priceCents\":4900,\"betaEnabled\":true}")"
  if [[ -z "${BOOK_ID}" ]]; then
    BOOK_ID="$(printf '%s' "${resp}" | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')"
  fi
done

for i in $(seq 1 50); do
  curl -sf -X POST "http://localhost:${APP_PORT}/api/catalog/books/${BOOK_ID}/orders" \
    -H "Content-Type: application/json" \
    -d "{\"customerId\":\"sub-${i}\",\"format\":\"BETA\"}" >/dev/null
done
echo "Seeded BOOK_ID=${BOOK_ID}"

echo "=== Running Hyperfoil: catalog-read ==="
jbang "${REPO_ROOT}/benchmarks/HyperfoilRunner.java" \
  "${KATA_DIR}/benchmarks/catalog-read.hf.yaml" \
  "PORT=${APP_PORT}" \
  "BOOK_ID=${BOOK_ID}"

echo "=== Running Hyperfoil: beta-publish-outbox ==="
jbang "${REPO_ROOT}/benchmarks/HyperfoilRunner.java" \
  "${KATA_DIR}/benchmarks/beta-publish-outbox.hf.yaml" \
  "PORT=${APP_PORT}" \
  "BOOK_ID=${BOOK_ID}"
