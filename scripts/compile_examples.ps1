# Windows x64. Uses only the pinned Arduino CLI with preinstalled local cores.
$ErrorActionPreference = 'Stop'
$tools = Join-Path $PSScriptRoot '../.local/avr'
$cli = Join-Path $tools 'cli/arduino-cli.exe'
if ((Get-FileHash -LiteralPath $cli -Algorithm SHA256).Hash -ne 'C757F5143104FE1997DDD5C09B258C207352C9C556E4C0327963F921D00FECE4') {
    throw 'Expected reviewed Arduino CLI 1.6.1 for Windows x64'
}
$env:ARDUINO_DIRECTORIES_DATA = Join-Path $tools 'data'
$env:ARDUINO_DIRECTORIES_DOWNLOADS = Join-Path $tools 'download'
$env:ARDUINO_DIRECTORIES_USER = Join-Path $tools 'user'
$output = python (Join-Path $PSScriptRoot 'compile_examples.py')
if ($LASTEXITCODE -ne 0) { throw 'Sketch validation failed' }
$results = [ordered]@{}
foreach ($name in 'uno','heartbeat','range','esp','wifi') {
    $board = if ($name -in 'esp','wifi') { 'esp32:esp32:esp32' } else { 'arduino:avr:uno' }
    $folder = Join-Path $output $name
    $log = Join-Path $output "$name.txt"
    & $cli compile --jobs 2 --warnings all --fqbn $board $folder *> $log
    $code = $LASTEXITCODE
    $results[$name] = @{
        fqbn = $board
        exit = $code
        sha256 = (Get-FileHash -LiteralPath (Join-Path $folder "$name.ino")).Hash.ToLowerInvariant()
        warnings = @(Select-String -Path $log -Pattern 'warning:').Count
        memory = @(Get-Content $log | Where-Object { $_ -match '^(Sketch uses|Global variables use)' })
    }
    Write-Output "$name exit $code"
}
$results | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath (Join-Path $output 'results.json') -Encoding utf8
Write-Output $output
if ($results.Values.exit -ne 0) { throw 'Firmware compilation failed' }
