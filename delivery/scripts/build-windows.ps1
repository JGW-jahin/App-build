$ErrorActionPreference = 'Stop'
$project = Join-Path $PSScriptRoot '..\apps\windows\TimerWindows\TimerWindows.csproj'
$out = Join-Path $PSScriptRoot '..\output\windows'
dotnet publish $project -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -o $out
if ($LASTEXITCODE -ne 0) { throw 'dotnet publish failed' }
$exe = Join-Path $out 'timer.exe'
if (-not (Test-Path $exe)) { throw "timer.exe was not produced at $exe" }
