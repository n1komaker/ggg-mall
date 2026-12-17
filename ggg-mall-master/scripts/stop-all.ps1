# 停止全部微服务与本机中间件
param(
    [switch]$IncludeMiddleware
)
$ports = @(8070, 8093, 8040, 20300, 8010, 8050, 8100, 30000, 22200, 8090, 8030, 9601, 8001)
if ($IncludeMiddleware) {
    $ports += @(80, 3306, 6379, 8848, 9200, 9876, 10911)
}
foreach ($p in $ports) {
    Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue |
        ForEach-Object {
            Write-Host "Stopping PID $($_.OwningProcess) on port $p"
            Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue
        }
}
if ($IncludeMiddleware) {
    Get-Process nginx -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
}
Write-Host 'Stopped.'
