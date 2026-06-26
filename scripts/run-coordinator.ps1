param(
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Push-Location $projectRoot

try {
    if (-not $SkipBuild) {
        & .\scripts\compile.ps1
    }

    & java -cp out Intermediate.Coordinator
}
finally {
    Pop-Location
}
