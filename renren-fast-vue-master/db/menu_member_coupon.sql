-- 会员 / 优惠券菜单
-- 在 renren-fast 数据库执行；menu_id 可按实际情况调整避免冲突

-- 一级目录：会员管理
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 300, 0, '会员管理', NULL, NULL, 0, 'admin', 2
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 300);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 301, 300, '会员列表', 'member/member', NULL, 1, 'admin', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 301);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 302, 300, '会员等级', 'member/level', NULL, 1, 'admin', 2
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 302);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 300 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 300);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 301 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 301);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 302 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 302);

-- 一级目录：优惠券管理
INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 400, 0, '优惠券管理', NULL, NULL, 0, 'admin', 3
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 400);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 401, 400, '优惠券列表', 'coupon/coupon', NULL, 1, 'admin', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 401);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 402, 400, '满减优惠', 'coupon/full', NULL, 1, 'admin', 2
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 402);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 403, 400, '积分设置', 'coupon/bounds', NULL, 1, 'admin', 3
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 403);

INSERT INTO sys_menu (menu_id, parent_id, name, url, perms, type, icon, order_num)
SELECT 404, 400, '秒杀活动', 'coupon/seckill', NULL, 1, 'admin', 4
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 404);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 400 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 400);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 401 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 401);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 402 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 402);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 403 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 403);
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, 404 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_role_menu WHERE role_id = 1 AND menu_id = 404);
