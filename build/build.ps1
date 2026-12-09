# Rebuilds the client jar from ..\src.
#   build\lib\libs-only.jar  = Cheatbreaker-deobf.jar minus every class that has a source file (bundled libraries,
#                              resources, manifest, and the one class kept binary - see mappings\binary_only.txt)
#   other build\lib jars     = compile-only dependencies (not packaged): authlib 1.5.21, a javafx Point3D stub,
#                              UniMixins 0.3.2 and ASM 9.7, which the original loaded from its external libs\ folder.
# Needs a JDK 8 and a JDK 17 (two classes were originally built with a JDK 9+ javac; see REPORT.md section 8).
# usage:  powershell -ExecutionPolicy Bypass -File build\build.ps1 [-Jdk8 <dir>] [-Jdk17 <dir>] [-Out <jar>]
param(
    [string]$Jdk8 = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.432.6-hotspot',
    [string]$Jdk17 = 'C:\Program Files\Java\jdk-17',
    [string]$Out = "$PSScriptRoot\Cheatbreaker-built.jar"
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$lib = Join-Path $PSScriptRoot 'lib'
$classes = Join-Path $PSScriptRoot 'classes'
if (Test-Path $classes) { Remove-Item -Recurse -Force $classes }
New-Item -ItemType Directory $classes | Out-Null
$cp = (@('authlib-1.5.21.jar', 'libs-only.jar', 'javafx-stub.jar', 'unimixins-mixin-0.3.2.jar', 'asm-9.7.jar', 'asm-tree-9.7.jar', 'KeyMod v1.2 - MC 1.7.10.jar') | ForEach-Object { Join-Path $lib $_ }) -join ';'
$files = Join-Path $PSScriptRoot 'sources.txt'
Get-ChildItem (Join-Path $root 'src') -Recurse -Filter *.java | ForEach-Object { '"' + ($_.FullName.Replace([char]92, [char]47)) + '"' } | Set-Content -Encoding ascii $files
Write-Host 'javac (JDK 8) ...'
& "$Jdk8\bin\javac.exe" -J-Xmx4g -nowarn -encoding UTF-8 -source 8 -target 8 -proc:none -cp $cp -d $classes "@$files"
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
Write-Host 'javac (JDK 17, --release 8) for FPIcon and HudCache ...'
& "$Jdk17\bin\javac.exe" -nowarn -encoding UTF-8 --release 8 -proc:none -Xlint:-options -cp "$classes;$cp" -d $classes `
    (Join-Path $root 'src\com\cheatbreaker\client\custom\FPIcon.java') (Join-Path $root 'src\com\cheatbreaker\client\custom\HudCache.java')
if ($LASTEXITCODE -ne 0) { throw 'javac (JDK 17) failed' }
Write-Host 'packaging ...'
Copy-Item -Force (Join-Path $lib 'libs-only.jar') $Out
& "$Jdk8\bin\jar.exe" uf $Out -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
Write-Host "built $Out"
