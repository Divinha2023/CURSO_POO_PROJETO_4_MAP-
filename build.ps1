$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$bin = Join-Path $root "bin"
$libs = (Get-ChildItem (Join-Path $root "lib\*.jar") | ForEach-Object { $_.FullName }) -join ";"
$sources = Get-ChildItem (Join-Path $root "src") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }

New-Item -ItemType Directory -Force $bin | Out-Null
javac -cp $libs -d $bin $sources
