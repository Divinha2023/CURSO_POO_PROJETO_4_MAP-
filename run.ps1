$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
& (Join-Path $root "build.ps1")

$libs = (Get-ChildItem (Join-Path $root "lib\*.jar") | ForEach-Object { $_.FullName }) -join ";"
$classpath = (Join-Path $root "bin") + ";" + $libs

java -cp $classpath module4.EarthquakeCityMap
