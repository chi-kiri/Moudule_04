param(
    [string]$RepositoryPath = "C:/medical-config-repo"
)
$ErrorActionPreference = "Stop"

function Invoke-Git {
    & git @args
    if ($LASTEXITCODE -ne 0) {
        throw "Git failed. Check the error above and your Git user.name / user.email."
    }
}

$names = @("patient-service.properties", "patient-service-dev.properties", "patient-service-prod.properties")
$sourceDirectory = Join-Path $PSScriptRoot "medical-config-repo"
New-Item -ItemType Directory -Path $RepositoryPath -Force | Out-Null
$RepositoryPath = (Resolve-Path $RepositoryPath).Path

if (-not (Test-Path (Join-Path $RepositoryPath ".git"))) {
    foreach ($name in $names) {
        if (Test-Path (Join-Path $RepositoryPath $name)) {
            throw "Existing unversioned config file. Choose another RepositoryPath."
        }
    }
    Invoke-Git -C $RepositoryPath init -b main
}
$branch = & git -C $RepositoryPath branch --show-current
if ($LASTEXITCODE -ne 0 -or $branch.Trim() -ne "main") {
    throw "This setup script expects branch main."
}
$changes = & git -C $RepositoryPath status --porcelain -- @names
if ($LASTEXITCODE -ne 0 -or $changes) {
    throw "Commit your existing config changes before running this script."
}
foreach ($name in $names) {
    if (-not (Test-Path (Join-Path $sourceDirectory $name))) {
        throw "Missing source file: $name"
    }
}
foreach ($name in $names) {
    Copy-Item (Join-Path $sourceDirectory $name) (Join-Path $RepositoryPath $name) -Force
}
Invoke-Git -C $RepositoryPath add -- @names
& git -C $RepositoryPath diff --cached --quiet -- @names
$diffStatus = $LASTEXITCODE
if ($diffStatus -eq 1) {
    Invoke-Git -C $RepositoryPath commit -m "Update patient service configuration" -- @names
} elseif ($diffStatus -ne 0) {
    throw "Could not check staged changes."
}
$uri = ([System.Uri]($RepositoryPath + [System.IO.Path]::DirectorySeparatorChar)).AbsoluteUri.TrimEnd("/")
Write-Host "Config repository: $uri"
Write-Host "Start Config Server, then Patient Service with --spring.profiles.active=dev or prod."
