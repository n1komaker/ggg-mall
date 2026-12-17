# 一键构建并启动全部 12 个微服务（使用本机 Corretto JDK 8 + Maven 3.9.11，中间件在 127.0.0.1）
param(
    [switch]$SkipBuild
)
$ErrorActionPreference = 'Continue'
$Root   = Split-Path $PSScriptRoot -Parent
$LogDir = Join-Path $PSScriptRoot 'logs'
$Jdk8   = 'C:\Users\Administrator\.jdks\corretto-1.8.0_514'
$Java   = Join-Path $Jdk8 'bin\java.exe'
$Mvn    = 'E:\apache-maven-3.9.11\bin\mvn.cmd'
$env:JAVA_HOME = $Jdk8
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

if (-not $SkipBuild) {
    Push-Location $Root
    & $Mvn -q -N -DskipTests install
    Pop-Location
    Push-Location (Join-Path $Root 'mall-commons')
    & $Mvn -q -DskipTests install
    Pop-Location
}

$mods = @(
    @{ Name = 'gateway'; Dir = 'mall-gateway';      Port = 8070 },
    @{ Name = 'renren';  Dir = 'renren-fast-master'; Port = 8093 },
    @{ Name = 'product'; Dir = 'mall-product';      Port = 8040 },
    @{ Name = 'member';  Dir = 'mall-member';       Port = 20300 },
    @{ Name = 'coupon';  Dir = 'mall-coupon';       Port = 8010 },
    @{ Name = 'ware';    Dir = 'mall-ware';         Port = 8050 },
    @{ Name = 'third';   Dir = 'mall-third-party';  Port = 8100 },
    @{ Name = 'auth';    Dir = 'mall-auth_server';  Port = 30000 },
    @{ Name = 'cart';    Dir = 'mall-cart';         Port = 22200 },
    @{ Name = 'search';  Dir = 'mall-search';       Port = 8090 },
    @{ Name = 'order';   Dir = 'mall-order';        Port = 8030 },
    @{ Name = 'seckill'; Dir = 'mall-seckill';      Port = 9601 }
)

foreach ($m in $mods) {
    Get-NetTCPConnection -LocalPort $m.Port -State Listen -EA SilentlyContinue |
        ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -EA SilentlyContinue }
}

foreach ($m in $mods) {
    $dir = Join-Path $Root $m.Dir
    if (-not (Test-Path $dir)) { Write-Host "skip missing $($m.Dir)"; continue }
    if (-not $SkipBuild) {
        Write-Host "Building $($m.Name) ..."
        Push-Location $dir
        & $Mvn -q -DskipTests package
        $code = $LASTEXITCODE
        Pop-Location
        if ($code -ne 0) { Write-Host "BUILD FAIL $($m.Name)"; continue }
    }
    $jar = Get-ChildItem (Join-Path $dir 'target\*.jar') -EA SilentlyContinue |
        Where-Object { $_.Name -notmatch 'sources|original|javadoc' } | Select-Object -First 1
    if (-not $jar) { Write-Host "NO JAR $($m.Name) (run without -SkipBuild)"; continue }
    $log = Join-Path $LogDir ("{0}.log" -f $m.Name)
    $err = Join-Path $LogDir ("{0}.err.log" -f $m.Name)
    Start-Process -FilePath $Java -ArgumentList '-Xms128m', '-Xmx256m', '-Dfile.encoding=UTF-8', '-jar', $jar.FullName `
        -RedirectStandardOutput $log -RedirectStandardError $err -WindowStyle Hidden | Out-Null
    Write-Host "Started $($m.Name) (port $($m.Port)) -> $($jar.Name)"
}

Write-Host "Done. Check logs under $LogDir"
Write-Host "Nacos console: http://127.0.0.1:8848/nacos (nacos/nacos)"
Write-Host "Gateway: http://127.0.0.1:8070"
