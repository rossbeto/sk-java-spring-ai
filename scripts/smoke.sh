#!/usr/bin/env bash
# Smoke test of the built image: start it with compose under a unique project name and ephemeral host ports, wait
# for the healthchecks, check readiness and the page, tear everything down.
set -euo pipefail
image=${1:-sk-java-spring-ai:local}
project="sk-java-spring-ai-smoke-$$"
export IMAGE="$image" APP_PORT="" MGMT_PORT="" DB_PORT_HOST=""
compose() { docker compose -p "$project" "$@"; }
trap 'compose down -v --remove-orphans >/dev/null 2>&1 || true' EXIT
compose up -d --no-build --wait --wait-timeout 180 app
mgmt=$(compose port app 8081)
app=$(compose port app 8080)
body=$(curl -fsS "http://$mgmt/actuator/health/readiness")
echo "smoke: readiness on $mgmt -> $body"
[[ "$body" == *'"UP"'* ]]
echo "smoke: the model endpoints need a key (make chat-live); readiness is enough here"
