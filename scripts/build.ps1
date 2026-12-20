param(
    [string]$OutputDirectory,
    [switch]$IncludeTests
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot

if (-not $OutputDirectory) {
    $OutputDirectory = Join-Path $root "out/nexchat-dev"
}

$directories = @(
    (Join-Path $root "src")
)

if ($IncludeTests) {
    $directories += (Join-Path $root "tests")
}

$sources = @(
    Get-ChildItem -Path $directories -Recurse -File -Filter "*.java" |
        Select-Object -ExpandProperty FullName
)

if ($sources.Count -eq 0) {
    throw "No Java source files found."
}

New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null

javac -encoding UTF-8 -Xlint:all -Werror -d "$OutputDirectory" @sources

if ($LASTEXITCODE -ne 0) {
    throw "Java compilation failed."
}

Write-Host "Build completed successfully."
Write-Host "Output: $OutputDirectory"
