#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
db=(docker compose -p books-test -f compose.test.yaml)
trap '"${db[@]}" down -v' EXIT
"${db[@]}" up -d --wait

SPRING_PROFILES_ACTIVE=dev \
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/books_test \
./gradlew test --tests "*BooksMvcTest" --rerun
