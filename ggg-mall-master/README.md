# ggg 商城（本机环境说明）

本仓库已统一为 **ggg** 命名：Java 包 `com.ggg.mall.*`、聚合工程 `ggg-mall`、域名 `*.ggg.com`。

## 服务启动

中间件需已在 `192.168.181.131` 运行（Nacos/Redis/MySQL/ES）。

一键启动常用模块：

```powershell
powershell -ExecutionPolicy Bypass -File E:\mall-project\ggg-mall-master\scripts\start-all.ps1
```

日志目录：`scripts/logs/`。

### 常见启动失败

| 现象 | 处理 |
|------|------|
| Gateway：`ClassNotFoundException: ...sentinel...Converter` | 已在 `mall-gateway/pom.xml` 补齐 Sentinel 依赖，Maven Reload 后重新运行 |
| 依赖找不到 `com.ggg.mall:ggg-mall` | 先在根目录执行 `mvn -N install`，再 `mall-commons` 执行 `mvn install` |
| IDEA 红字 / 跑不起来 | 打开 `ggg-mall-master`，Maven Reload，Project SDK 选 JDK 8 |

## IntelliJ IDEA 打开方式

推荐直接打开后端目录：

`E:\mall-project\ggg-mall-master`

或继续打开外层 `E:\mall-project`（已配置指向内部 `ggg-mall-master/pom.xml`）。

打开后请执行：

1. **File → Invalidate Caches → Invalidate and Restart**（若模块仍异常）
2. 右侧 **Maven** 工具窗口 → 点刷新，确认根项目 `ggg-mall` 及子模块全部出现
3. **File → Project Structure → Project SDK** 选 **JDK 8**（本工程 Java 8 / Spring Boot 2.4）
4. 若依赖飘红：对根 `pom.xml` 右键 **Maven → Reload project**

已预置全部模块的 `.iml` 与 `.idea`；也可运行 `python scripts/fix_idea_project.py` 重新生成。

## 环境约定

| 项 | 值 |
|----|-----|
| Docker / 中间件 IP | `192.168.181.131` |
| 一级域名 / Session Cookie | `ggg.com` / `gggsession` |
| 前台域名 | `mall` / `item` / `search` / `auth` / `cart` / `order` / `seckill`.ggg.com |
| 网关 | 本机 `8070`，Nginx 反代到宿主机 `192.168.181.1:8070` |
| 品牌文案 | `ggg商城` |

中间件端口（均在 `192.168.181.131`）：

- Nacos `8848`
- Redis `6379`
- MySQL `3306`（账号 `root` / `root`）
- Elasticsearch `9200`
- RocketMQ NameServer `9876`（订单 / 秒杀需要时）

## hosts

把 [`scripts/hosts.snippet`](scripts/hosts.snippet) 追加到：

`C:\Windows\System32\drivers\etc\hosts`

若缺少 `order.ggg.com` / `seckill.ggg.com`，可右键管理员运行：

[`scripts/hosts.append.ps1`](scripts/hosts.append.ps1)

## Nginx

配置文件：[`scripts/nginx-mall.conf`](scripts/nginx-mall.conf)

同步到虚拟机（示例）：

```bash
# 在 Windows 上用 scp/sftp 上传后：
cp nginx-mall.conf /mydata/nginx/conf/conf.d/mall.conf
docker exec -it nginx nginx -s reload
```

也可用仓库脚本（需 VM root 密码，默认与历史环境一致）：

```bash
python scripts/sync_nginx.py
```

静态资源可放在 VM：`/mydata/nginx/html/static/{index,cart,search,item,...}`；没有本地文件时会回源到网关。

## 后台 Vue

[`renren-fast-vue-master`](../renren-fast-vue-master) 默认 `baseUrl` 为 `http://localhost:8070/app`，一般无需修改。

## 建议启动顺序

1. 确认 VM 上 Nacos / Redis / MySQL / ES（及可选 MQ）已启动  
2. `renren-fast`（后台）  
3. `mall-gateway`（8070）  
4. `mall-product` / `mall-member` / `mall-ware` / `mall-coupon` / `mall-third-party`  
5. `mall-auth_server` / `mall-cart` / `mall-search` / `mall-order` / `mall-seckill`（按需）  
6. 浏览器访问 `http://mall.ggg.com`、`http://auth.ggg.com`

## 本地化脚本

一次性替换工具：[`scripts/_localize.py`](scripts/_localize.py)（已执行过，无需重复跑，除非重新拉别人的包）。

## 明确未改动

- Java 包名仍为 `com.ggg.*`
- 业务接口、库表结构、功能代码逻辑未改
- 阿里云 OSS / 短信密钥仍是原仓库配置；失效时需自行更换
