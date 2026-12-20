$ErrorActionPreference = "Stop"

$output = Join-Path ([System.IO.Path]::GetTempPath()) (
    "nexchat-tests-" + [guid]::NewGuid().ToString()
)

$suites = @(
    "chatgui.ServerIntegrationTest",
    "chatgui.ProtocolValidationTest",
    "chatgui.ProtocolLineReaderTest",
    "chatgui.HandshakeTimeoutTest",
    "ConsoleChatTest"
)

try {
    & "$PSScriptRoot/build.ps1" -OutputDirectory $output -IncludeTests

    foreach ($suite in $suites) {
        Write-Host "`nRunning $suite"

        java -cp "$output" $suite

        if ($LASTEXITCODE -ne 0) {
            throw "Test suite failed: $suite"
        }
    }

    Write-Host "`nAll test suites passed."
}
finally {
    if (Test-Path $output) {
        Remove-Item -LiteralPath $output -Recurse -Force
    }
}
