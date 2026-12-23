$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

New-Item -ItemType Directory -Force -Path "$root\bin" | Out-Null
New-Item -ItemType Directory -Force -Path "$root\dist\lib" | Out-Null

$javaFiles = Get-ChildItem -Recurse -Filter *.java "$root\src" | ForEach-Object { $_.FullName }
Write-Host "Compiling $($javaFiles.Count) Java source files..."
javac -encoding UTF-8 -cp "lib/*" -d bin $javaFiles

Copy-Item -Path "$root\lib\*.jar" -Destination "$root\dist\lib\" -Force
$libEntries = (Get-ChildItem "$root\lib\*.jar" | ForEach-Object { "lib/" + $_.Name }) -join " "
$manifestContent = "Manifest-Version: 1.0`r`nMain-Class: MyGudangApp`r`nClass-Path: $libEntries`r`n"
[System.IO.File]::WriteAllText("$root\bin\MANIFEST.MF", $manifestContent, [System.Text.Encoding]::ASCII)

jar cfm "$root\dist\MyGudang.jar" "$root\bin\MANIFEST.MF" -C "$root\bin" .
Write-Host "Executable JAR generated at: $root\dist\MyGudang.jar"
