# 一键启动全部本机中间件（MySQL 8.0 / Redis 5.0 / Nacos 1.4.6 / ES 7.4.2+IK / RocketMQ 4.9.1 / Nginx 1.26.2）
$ErrorActionPreference = 'Continue'
$MwRoot   = 'E:\mall-project\local-middleware'
$Jdk8     = 'C:\Users\Administrator\.jdks\corretto-1.8.0_514'
$MySqlBin = 'D:\mysql-8.0.40-winx64\bin\mysqld.exe'
$RedisDir = 'D:\Redis-x64-5.0.14.1'

function Test-PortListening([int]$Port) {
    return $null -ne (Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
}

# 1. MySQL 8.0 (3306)
if (-not (Test-PortListening 3306)) {
    Start-Process -FilePath $MySqlBin -ArgumentList "--defaults-file=$MwRoot\my.ini" -WindowStyle Hidden
    Write-Host '[MySQL] Starting on 3306...'
} else { Write-Host '[MySQL] Already listening on 3306' }

# 2. Redis 5.0 (6379)
if (-not (Test-PortListening 6379)) {
    Start-Process -FilePath "$RedisDir\redis-server.exe" -ArgumentList "$RedisDir\redis.windows.conf" -WorkingDirectory $RedisDir -WindowStyle Hidden
    Write-Host '[Redis] Starting on 6379...'
} else { Write-Host '[Redis] Already listening on 6379' }

# 3. Nacos 1.4.6 standalone (8848)
if (-not (Test-PortListening 8848)) {
    $env:JAVA_HOME = $Jdk8
    Start-Process -FilePath 'cmd.exe' -ArgumentList "/c set JAVA_HOME=$Jdk8&& set PATH=$Jdk8\bin;%PATH%&& cd /d $MwRoot\nacos\bin&& startup.cmd -m standalone" -WindowStyle Hidden
    Write-Host '[Nacos] Starting standalone on 8848...'
} else { Write-Host '[Nacos] Already listening on 8848' }

# 4. Elasticsearch 7.4.2 + IK (9200)
if (-not (Test-PortListening 9200)) {
    Start-Process -FilePath 'cmd.exe' -ArgumentList "/c set JAVA_HOME=$MwRoot\elasticsearch-7.4.2\jdk&& $MwRoot\elasticsearch-7.4.2\bin\elasticsearch.bat" -WindowStyle Hidden
    Write-Host '[Elasticsearch] Starting on 9200...'
} else { Write-Host '[Elasticsearch] Already listening on 9200' }

# 5. RocketMQ 4.9.1 NameServer (9876) & Broker (10911)
$RmqHome = "$MwRoot\rocketmq-all-4.9.1-bin-release"
if (-not (Test-PortListening 9876)) {
    Start-Process -FilePath 'cmd.exe' -ArgumentList "/c set JAVA_HOME=$Jdk8&& set ROCKETMQ_HOME=$RmqHome&& $RmqHome\bin\mqnamesrv.cmd" -WindowStyle Hidden
    Write-Host '[RocketMQ NameServer] Starting on 9876...'
    Start-Sleep -Seconds 3
} else { Write-Host '[RocketMQ NameServer] Already listening on 9876' }

if (-not (Test-PortListening 10911)) {
    Start-Process -FilePath 'cmd.exe' -ArgumentList "/c set JAVA_HOME=$Jdk8&& set ROCKETMQ_HOME=$RmqHome&& $RmqHome\bin\mqbroker.cmd -n 127.0.0.1:9876 -c $RmqHome\conf\broker-local.conf" -WindowStyle Hidden
    Write-Host '[RocketMQ Broker] Starting on 10911...'
} else { Write-Host '[RocketMQ Broker] Already listening on 10911' }

# 6. Nginx 1.26.2 (80)
if (-not (Test-PortListening 80)) {
    Start-Process -FilePath "$MwRoot\nginx-1.26.2\nginx.exe" -WorkingDirectory "$MwRoot\nginx-1.26.2" -WindowStyle Hidden
    Write-Host '[Nginx] Starting on 80...'
} else { Write-Host '[Nginx] Already listening on 80' }

Write-Host 'Done. Wait ~15s for Nacos/ES/RocketMQ to finish booting.'
