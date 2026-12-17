-- 仓储管理菜单
-- 在 renren-fast 数据库执行；menu_id 可按实际情况调整避免冲突

-- 一级目录：仓储管理
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 500, 0, '仓储管理', NULL, NULL, 0, 'admin', 4
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 500);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 501, 500, '仓库信息', 'ware/wareinfo', NULL, 1, 'config', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 501);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 502, 500, '商品库存', 'ware/sku', NULL, 1, 'config', 2
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 502);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 503, 500, '采购需求', 'ware/purchaseitem', NULL, 1, 'config', 3
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 503);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 504, 500, '采购单', 'ware/purchase', NULL, 1, 'config', 4
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 504);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 505, 500, '库存工作单', 'ware/task', NULL, 1, 'config', 5
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 505);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 506, 500, '工作单明细', 'ware/wareordertaskdetail', NULL, 1, 'config', 6
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 506);

-- 授权给管理员角色（role_id=1）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 500 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 500);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 501 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 501);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 502 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 502);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 503 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 503);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 504 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 504);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 505 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 505);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 506 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 506);
