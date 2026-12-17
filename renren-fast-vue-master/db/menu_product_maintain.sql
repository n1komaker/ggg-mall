-- 商品维护菜单（规格参数 / 销售属性 / 属性分组）
-- 在 renren-fast 数据库执行；menu_id 可按实际情况调整避免冲突

-- 一级目录：商品维护
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 200, 0, '商品维护', NULL, NULL, 0, 'admin', 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 200);

-- 二级菜单（type=1 才会显示为页面）
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 201, 200, '规格参数', 'product/baseattr', NULL, 1, 'config', 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 201);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 202, 200, '销售属性', 'product/saleattr', NULL, 1, 'config', 2
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 202);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 203, 200, '属性分组', 'product/attrgroup', NULL, 1, 'config', 3
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 203);

-- 授权给管理员角色（role_id=1）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 201 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 201);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 202 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 202);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 203 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 203);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 200 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 200);

-- 商品 SPU / SKU / 发布
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 204, 200, 'SPU管理', 'product/spu', NULL, 1, 'config', 4
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 204);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 205, 200, 'SKU管理', 'product/manager', NULL, 1, 'config', 5
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 205);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 206, 200, '发布商品', 'product/spuadd', NULL, 1, 'config', 6
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 206);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 204 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 204);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 205 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 205);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 206 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 206);

-- UPDATE sys_menu SET url = 'product/baseattr', type = 1 WHERE name = '规格参数';
-- UPDATE sys_menu SET url = 'product/saleattr', type = 1 WHERE name = '销售属性';
-- UPDATE sys_menu SET url = 'product/attrgroup', type = 1 WHERE name = '属性分组';
