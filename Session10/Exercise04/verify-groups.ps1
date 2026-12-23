$ErrorActionPreference = "Stop"
$compose = Join-Path $PSScriptRoot "docker-compose.yml"
foreach ($group in @("inventory-group", "notification-group")) {
    docker compose -f $compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group $group
    if ($LASTEXITCODE -ne 0) { throw "Khong kiem tra duoc group $group. Hay chay hai Consumer truoc." }
}
