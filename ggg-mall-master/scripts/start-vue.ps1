# 启动 renren-fast-vue 后台管理前端（使用便携版 Node 16.20.2，匹配 node-sass ABI 93）
$NodeDir = 'E:\mall-project\local-middleware\node-v16.20.2-win-x64'
$env:PATH = "$NodeDir;$env:PATH"
Set-Location 'E:\mall-project\renren-fast-vue-master'
& "$NodeDir\npm.cmd" run dev
