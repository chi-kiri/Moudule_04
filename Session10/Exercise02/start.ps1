$ErrorActionPreference = "Stop"
$compose = Join-Path $PSScriptRoot "docker-compose.yml"
docker compose -f $compose up -d --wait kafka
if ($LASTEXITCODE -ne 0) { throw "Kafka chua san sang. Kiem tra Docker Desktop va cong 9092." }
docker compose -f $compose run --rm --no-deps topic-init
if ($LASTEXITCODE -ne 0) { throw "Tao hoac kiem tra Topic that bai." }
