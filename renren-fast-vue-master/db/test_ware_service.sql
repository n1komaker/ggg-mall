-- =============================================================================
-- 仓储服务全链路测试数据（配合 test_product_service.sql）
-- =============================================================================
-- 执行前请确认数据库名与 application.yml 一致：
--   mall-wms -> mall-ware
--
-- 测试 ID 段：9000 ~ 9099（与 product 测试数据对齐）
--
-- 建议执行顺序：test_product_service.sql → 本脚本 → menu_ware.sql
-- 执行后重启 mall-ware / mall-order / mall-product，前端重新登录
-- =============================================================================

USE `mall-wms`;

-- 采购项 reason 列（MySQL 8+ 可重复执行）
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'wms_purchase_detail' AND COLUMN_NAME = 'reason'
);
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE wms_purchase_detail ADD COLUMN reason varchar(255) NULL COMMENT ''失败原因''',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 清理本脚本测试数据（按依赖倒序）
DELETE FROM wms_ware_order_task_detail WHERE id IN (90001, 90002);
DELETE FROM wms_ware_order_task WHERE id = 90001;
DELETE FROM wms_purchase_detail WHERE id IN (90001, 90002, 90003, 90004, 90005);
DELETE FROM wms_purchase WHERE id IN (90001, 90002, 90003);
DELETE FROM wms_ware_sku WHERE id IN (90001, 90002);
DELETE FROM wms_ware_info WHERE id IN (9001, 9002);

-- 1. 仓库信息
INSERT INTO wms_ware_info (id, name, address, areacode)
VALUES
(9001, '测试-华东仓', '上海市浦东新区测试路1号', '310115'),
(9002, '测试-华南仓', '广州市天河区测试路2号', '440106');

-- 2. 商品库存（关联 product 测试 SKU 9000101 / 9000102）
INSERT INTO wms_ware_sku (id, sku_id, ware_id, stock, sku_name, stock_locked)
VALUES
(90001, 9000101, 9001, 100, '测试商品-智能手机X1 黑色 标准版', 0),
(90002, 9000102, 9001, 50,  '测试商品-智能手机X1 白色 Pro版', 0);

-- 3. 采购单
-- 90001 新建可合单/领取；90002 已分配；90003 已领取（用于完成采购弹窗）
INSERT INTO wms_purchase (id, assignee_id, assignee_name, phone, priority, status, ware_id, amount, create_time, update_time)
VALUES
(90001, NULL, NULL, NULL, 0, 0, 9001, 0.00, NOW(), NOW()),
(90002, NULL, NULL, NULL, 0, 1, 9002, 14997.00, NOW(), NOW()),
(90003, NULL, '测试采购员', '13800000001', 0, 2, 9001, 9998.00, NOW(), NOW());

-- 4. 采购需求
INSERT INTO wms_purchase_detail (id, purchase_id, sku_id, sku_num, sku_price, ware_id, status, reason)
VALUES
(90001, NULL, 9000101, 10, 4999.00, 9001, 0, NULL),
(90002, NULL, 9000102, 5,  5999.00, 9001, 0, NULL),
(90003, 90002, 9000101, 3, 4999.00, 9002, 1, NULL),
(90004, 90003, 9000101, 2, 4999.00, 9001, 2, NULL),
(90005, 90003, 9000102, 1, 5999.00, 9001, 2, NULL);

-- 5. 库存工作单（待发货，用于出库测试）
INSERT INTO wms_ware_order_task (id, order_id, order_sn, consignee, consignee_tel, delivery_address,
    order_comment, payment_way, task_status, order_body, tracking_no, create_time, ware_id, task_comment)
VALUES
(90001, 900001, 'TEST-SN-900001', '测试收货人', '13800000002', '上海市测试路99号',
    '测试订单', 1, 1, '测试商品-智能手机X1', NULL, NOW(), 9001, '测试工作单');

INSERT INTO wms_ware_order_task_detail (id, sku_id, sku_name, sku_num, task_id)
VALUES
(90001, 9000101, '测试商品-智能手机X1 黑色 标准版', 1, 90001),
(90002, 9000102, '测试商品-智能手机X1 白色 Pro版', 1, 90001);

-- 为工作单测试预锁库存（模拟 lockStock 后状态）
UPDATE wms_ware_sku SET stock_locked = 1 WHERE id = 90001;
UPDATE wms_ware_sku SET stock_locked = 1 WHERE id = 90002;
