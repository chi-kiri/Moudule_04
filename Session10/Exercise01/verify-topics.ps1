$ErrorActionPreference = "Stop"
$compose = Join-Path $PSScriptRoot "docker-compose.yml"
docker compose -f $compose exec -T kafka bash /scripts/verify-topics.sh
if ($LASTEXITCODE -ne 0) { throw "So luong Partition khong dung hoac Kafka chua san sang." }
