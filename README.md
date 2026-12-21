# ggg-mall

一个基于 Spring Cloud Alibaba 的分布式微服务电商系统，包含商品、搜索、认证、购物车、订单、库存、会员、优惠券、秒杀等核心服务，以及后台管理前端与本地联调脚本。

## 技术栈

- **后端**：Java 8、Spring Boot 2.4、Spring Cloud Alibaba（Nacos、Gateway、OpenFeign、Sentinel）、MyBatis-Plus
- **数据与中间件**：MySQL、Redis / Redisson、RocketMQ、Elasticsearch、Nginx
- **后台前端**：Vue 2、Element UI（`renren-fast-vue-master`）

## 模块划分

```text
ggg-mall/
├─ ggg-mall-master/              # Spring Cloud 微服务聚合工程
│  ├─ mall-gateway/              # API 网关（路径前缀与子域名路由、限流）
│  ├─ mall-auth_server/          # 认证中心（Spring Session + Redis 共享登录态）
│  ├─ mall-product/              # 商品、分类、品牌与 SKU 管理
│  ├─ mall-search/               # 基于 Elasticsearch 的商品检索与多条件聚合
│  ├─ mall-cart/                 # 购物车服务
│  ├─ mall-order/                # 订单服务（令牌防重提交、异步并发查询、支付流程）
│  ├─ mall-ware/                 # 仓储与库存锁定服务
│  ├─ mall-member/               # 会员与收货地址服务
│  ├─ mall-coupon/               # 优惠券与营销活动服务
│  ├─ mall-seckill/              # 秒杀服务（Redisson 分布式锁、信号量、RocketMQ 异步下单）
│  ├─ mall-third-party/          # 第三方存储与短信服务
│  ├─ mall-commons/              # 公共实体、常量与工具类
│  ├─ renren-fast-master/        # 后台管理接口服务
│  ├─ renren-generator-master/   # 代码生成器
│  └─ scripts/                   # 本地启动、停止与 Nginx/Hosts 辅助脚本
├─ renren-fast-vue-master/       # 后台管理系统前端
└─ local-middleware/             # 本地 Nginx 配置与数据库初始化 SQL
```

## 本地运行

### 1. 准备基础中间件

启动 MySQL、Redis、Nacos、Elasticsearch 与 RocketMQ，并导入 `local-middleware/` 下的表结构与基础数据脚本：

- `local-middleware/mall_schemas.sql`
- `local-middleware/seed_mall_catalog.sql`

### 2. 安装公共依赖

在 `ggg-mall-master/` 目录下执行：

```bash
mvn -N install
cd mall-commons && mvn install
```

### 3. 启动微服务与前端

- 后端可通过 IDE 打开 `ggg-mall-master/pom.xml`（JDK 8）按需启动各模块，或参考 `ggg-mall-master/scripts/start-all.ps1` 批量启动。
- 后台管理前端：

```bash
cd renren-fast-vue-master
npm install
npm run dev
```

### 4. 本地域名与反向代理（可选）

若使用子域名访问（如 `mall.ggg.com`、`search.ggg.com`、`order.ggg.com`、`seckill.ggg.com`），可参考 `ggg-mall-master/scripts/hosts.snippet` 与 `ggg-mall-master/scripts/nginx-mall.conf` 配置本地 Hosts 和 Nginx 反向代理（默认网关端口 `8070`）。
