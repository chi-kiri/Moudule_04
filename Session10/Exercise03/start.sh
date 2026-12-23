#!/usr/bin/env bash
set -euo pipefail
compose="$(dirname "${BASH_SOURCE[0]}")/docker-compose.yml"
docker compose -f "$compose" up -d --wait kafka postgres
docker compose -f "$compose" run --rm --no-deps topic-init
