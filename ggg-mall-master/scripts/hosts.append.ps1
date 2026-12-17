# 以管理员身份运行：补齐全部 *.ggg.com hosts
$hostsPath = Join-Path $env:WINDIR 'System32\drivers\etc\hosts'
$entries = @(
    '127.0.0.1 mall.ggg.com',
    '127.0.0.1 item.ggg.com',
    '127.0.0.1 search.ggg.com',
    '127.0.0.1 auth.ggg.com',
    '127.0.0.1 cart.ggg.com',
    '127.0.0.1 order.ggg.com',
    '127.0.0.1 seckill.ggg.com'
)

$existing = Get-Content $hostsPath -ErrorAction Stop
$toAdd = @()
foreach ($e in $entries) {
    $name = ($e -split '\s+')[-1]
    if (-not ($existing | Where-Object { $_ -match [regex]::Escape($name) })) {
        $toAdd += $e
    }
}

if ($toAdd.Count -eq 0) {
    Write-Host 'Hosts entries already present.'
    exit 0
}

try {
    Add-Content -Path $hostsPath -Value $toAdd -ErrorAction Stop
    Write-Host 'Hosts entries appended successfully:'
    $toAdd | ForEach-Object { Write-Host "  $_" }
}
catch {
    Write-Warning '请右键“以管理员身份运行”本脚本，或手动把以下行写入 hosts：'
    $toAdd | ForEach-Object { Write-Host $_ }
    exit 1
}
