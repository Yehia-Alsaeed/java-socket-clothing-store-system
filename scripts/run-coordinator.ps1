param(
    [switch]$SkipBuild,
    [switch]$Headless
)

$ErrorActionPreference = "Stop"

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Push-Location $projectRoot

try {
    if (-not $SkipBuild) {
        & .\scripts\compile.ps1
    }

    if ($Headless) {
        & java -cp out Intermediate.Coordinator --headless
    }
    else {
        & java -cp out Intermediate.Coordinator
    }
}
finally {
    Pop-Location
}
