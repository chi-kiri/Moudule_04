$ErrorActionPreference = "Stop"
$compose = Join-Path $PSScriptRoot "docker-compose.yml"
docker compose -f $compose exec -T postgres psql -U inventory -d inventory_db -c "SELECT * FROM medicines ORDER BY id;" -c "SELECT * FROM orders ORDER BY processed_at;"
if ($LASTEXITCODE -ne 0) { throw "Khong doc duoc du lieu kho." }
