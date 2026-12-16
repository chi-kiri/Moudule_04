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

$source = Join-Path $PSScriptRoot "medical-config-repo/patient-service.properties"
New-Item -ItemType Directory -Path $RepositoryPath -Force | Out-Null
$RepositoryPath = (Resolve-Path $RepositoryPath).Path
$target = Join-Path $RepositoryPath "patient-service.properties"

if (Test-Path $target) {
    if ((Get-FileHash $source).Hash -ne (Get-FileHash $target).Hash) {
        throw "Existing patient-service.properties is different. Choose another RepositoryPath."
    }
} else {
    Copy-Item $source $target
}

if (-not (Test-Path (Join-Path $RepositoryPath ".git"))) {
    Invoke-Git -C $RepositoryPath init -b main
}
$branch = & git -C $RepositoryPath branch --show-current
if ($LASTEXITCODE -ne 0 -or $branch.Trim() -ne "main") {
    throw "Repository must use main. Set CONFIG_GIT_LABEL if you use another branch."
}
Invoke-Git -C $RepositoryPath add -- patient-service.properties
& git -C $RepositoryPath diff --cached --quiet
$diffStatus = $LASTEXITCODE
if ($diffStatus -eq 1) {
    Invoke-Git -C $RepositoryPath commit -m "Add patient service configuration" -- patient-service.properties
} elseif ($diffStatus -ne 0) {
    throw "Could not check staged changes."
}
$uri = ([System.Uri]($RepositoryPath + [System.IO.Path]::DirectorySeparatorChar)).AbsoluteUri.TrimEnd("/")
Write-Host "Config repository: $uri"
Write-Host "If this is not C:/medical-config-repo, set CONFIG_GIT_URI to the URI above."
