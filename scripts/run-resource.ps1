param(
    [ValidateRange(1, 2)]
    [int]$Resource = 1,

    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Push-Location $projectRoot

try {
    if (-not $SkipBuild) {
        & .\scripts\compile.ps1
    }

    & java -cp out "ServerSide.Resource$Resource"
}
finally {
    Pop-Location
}
