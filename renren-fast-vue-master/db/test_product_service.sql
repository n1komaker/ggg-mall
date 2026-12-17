-- =============================================================================
-- 商品服务全链路测试数据（课程 98-123 对应功能）
-- =============================================================================
-- 执行前请确认数据库名与 application.yml 一致：
--   mall-pms  -> mall-product
--   mall-ums  -> mall-member
--   mall-sms  -> mall-coupon
--
-- 测试 ID 段：9000 ~ 9099（避免与已有数据冲突）
--
-- 覆盖页面/API：
--   规格参数 / 销售属性 / 属性分组 / 品牌 / 分类
--   发布商品 withattr + saveSpuInfo（含 SKU、规格、图集）
--   SPU 管理列表（分类/品牌/状态/关键字检索）
--   SKU 管理列表
--   会员等级（发布商品第 4 步会员价）
--   优惠券 Feign（SPU 积分、SKU 满减/折扣/会员价）
--   商品评论
--
-- 建议执行顺序：本脚本 → menu_product_maintain.sql → menu_member_coupon.sql
-- 执行后重启 mall-product / mall-member / mall-coupon，前端重新登录
-- =============================================================================

-- ========================= mall-pms =========================
USE `mall-pms`;

-- 清理本脚本测试数据（按依赖倒序）
DELETE FROM pms_sku_sale_attr_value WHERE sku_id IN (9000101, 9000102);
DELETE FROM pms_sku_images WHERE sku_id IN (9000101, 9000102);
DELETE FROM pms_sku_info WHERE spu_id = 90001;
DELETE FROM pms_product_attr_value WHERE spu_id = 90001;
DELETE FROM pms_spu_images WHERE spu_id = 90001;
DELETE FROM pms_spu_info_desc WHERE spu_id = 90001;
DELETE FROM pms_spu_comment WHERE spu_id = 90001;
DELETE FROM pms_spu_info WHERE id = 90001;
DELETE FROM pms_attr_attrgroup_relation WHERE attr_id IN (90001, 90002, 90003, 90004);
DELETE FROM pms_attr WHERE attr_id IN (90001, 90002, 90003, 90004);
DELETE FROM pms_attr_group WHERE attr_group_id IN (9001, 9002);
DELETE FROM pms_category_brand_relation WHERE id = 90001;
DELETE FROM pms_brand WHERE brand_id = 9001;
DELETE FROM pms_category WHERE cat_id IN (900111, 90011, 9001);

-- 1. 三级分类（发布商品 / SPU&SKU 检索用叶子分类 900111）
INSERT INTO pms_category (cat_id, name, parent_cid, cat_level, show_status, sort, icon, product_unit, product_count)
VALUES
(9001,  '测试-数码',     0,      1, 1, 100, 'el-icon-goods', '台', 0),
(90011, '测试-手机',     9001,   2, 1, 100, 'el-icon-mobile-phone', '台', 0),
(900111,'测试-智能手机', 90011,  3, 1, 100, 'el-icon-mobile', '台', 0);

-- 2. 品牌 + 分类品牌关联
INSERT INTO pms_brand (brand_id, name, logo, descript, show_status, first_letter, sort)
VALUES (9001, '测试品牌Alpha', 'https://via.placeholder.com/100', '测试品牌描述', 1, 'A', 100);

INSERT INTO pms_category_brand_relation (id, brand_id, catelog_id, brand_name, catelog_name)
VALUES (90001, 9001, 900111, '测试品牌Alpha', '测试-智能手机');

-- 3. 属性分组（withattr 接口）
INSERT INTO pms_attr_group (attr_group_id, attr_group_name, sort, descript, icon, catelog_id)
VALUES
(9001, '测试-主体参数', 1, '屏幕/内存等', 'el-icon-cpu', 900111),
(9002, '测试-网络参数', 2, '网络制式', 'el-icon-connection', 900111);

-- 4. 规格参数 attr_type=1；销售属性 attr_type=0
INSERT INTO pms_attr (attr_id, attr_name, search_type, icon, value_select, attr_type, enable, catelog_id, show_desc)
VALUES
(90001, '测试-屏幕尺寸', 1, 'el-icon-monitor', '6.1英寸;6.7英寸', 1, 1, 900111, 1),
(90002, '测试-运行内存', 1, 'el-icon-coin', '8GB;12GB', 1, 1, 900111, 1),
(90003, '测试-颜色',     0, 'el-icon-brush', '黑色;白色;蓝色', 0, 1, 900111, 0),
(90004, '测试-版本',     0, 'el-icon-box', '标准版;Pro版', 0, 1, 900111, 0);

INSERT INTO pms_attr_attrgroup_relation (id, attr_id, attr_group_id, attr_sort)
VALUES
(90001, 90001, 9001, 1),
(90002, 90002, 9001, 2);

-- 5. 完整 SPU + SKU（模拟 saveSpuInfo 落库结果，用于 SPU/SKU 管理页展示）
INSERT INTO pms_spu_info (id, spu_name, spu_description, catalog_id, brand_id, weight, publish_status, create_time, update_time)
VALUES (90001, '测试商品-智能手机X1', '全链路测试SPU', 900111, 9001, 0.200, 0, NOW(), NOW());

INSERT INTO pms_spu_info_desc (spu_id, decript)
VALUES (90001, 'https://via.placeholder.com/800x600?text=desc1_https://via.placeholder.com/800x600?text=desc2');

INSERT INTO pms_spu_images (id, spu_id, img_name, img_url, img_sort, default_img)
VALUES
(90001, 90001, '主图1', 'https://via.placeholder.com/400x400?text=spu1', 0, 1),
(90002, 90001, '主图2', 'https://via.placeholder.com/400x400?text=spu2', 1, 0);

INSERT INTO pms_product_attr_value (id, spu_id, attr_id, attr_name, attr_value, attr_sort, quick_show)
VALUES
(90001, 90001, 90001, '测试-屏幕尺寸', '6.7英寸', 0, 1),
(90002, 90001, 90002, '测试-运行内存', '12GB', 0, 1);

INSERT INTO pms_sku_info (sku_id, spu_id, sku_name, sku_desc, catalog_id, brand_id, sku_default_img, sku_title, sku_subtitle, price, sale_count)
VALUES
(9000101, 90001, '测试商品-智能手机X1 黑色 标准版', '黑色标准版', 900111, 9001,
 'https://via.placeholder.com/200x200?text=sku-black', '测试商品-智能手机X1 黑色 标准版', '限时测试SKU', 4999.00, 0),
(9000102, 90001, '测试商品-智能手机X1 白色 Pro版', '白色Pro版', 900111, 9001,
 'https://via.placeholder.com/200x200?text=sku-white', '测试商品-智能手机X1 白色 Pro版', 'Pro测试SKU', 5999.00, 0);

INSERT INTO pms_sku_sale_attr_value (id, sku_id, attr_id, attr_name, attr_value)
VALUES
(90001, 9000101, 90003, '测试-颜色', '黑色'),
(90002, 9000101, 90004, '测试-版本', '标准版'),
(90003, 9000102, 90003, '测试-颜色', '白色'),
(90004, 9000102, 90004, '测试-版本', 'Pro版');

INSERT INTO pms_sku_images (id, sku_id, img_url, img_sort, default_img)
VALUES
(90001, 9000101, 'https://via.placeholder.com/200x200?text=sku-black', 0, 1),
(90002, 9000102, 'https://via.placeholder.com/200x200?text=sku-white', 0, 1);

-- 6. 商品评论（content/comments 页面）
INSERT INTO pms_spu_comment (id, sku_id, spu_id, spu_name, member_nick_name, star, member_ip, create_time, show_status,
    spu_attributes, likes_count, reply_count, resources, content, member_icon, comment_type)
VALUES
(90001, 9000101, 90001, '测试商品-智能手机X1', '测试用户A', 5, '127.0.0.1', NOW(), 1,
 '黑色 标准版', 3, 0, '[]', '全链路测试评论，商品服务验证通过。', '', 0);

-- 7. 第二条 SPU（上架状态，用于 SPU 状态筛选测试）
INSERT INTO pms_spu_info (id, spu_name, spu_description, catalog_id, brand_id, weight, publish_status, create_time, update_time)
VALUES (90002, '测试商品-已上架样机', 'publishStatus=1 测试', 900111, 9001, 0.180, 1, NOW(), NOW());


-- ========================= mall-ums =========================
USE `mall-ums`;

DELETE FROM ums_member_level WHERE id IN (9001, 9002);

-- 发布商品 spuadd 第 4 步会员价（priviledge_member_price=1 才会出现在表格）
INSERT INTO ums_member_level (id, name, growth_point, default_status, free_freight_point, comment_growth_point,
    priviledge_free_freight, priviledge_member_price, priviledge_birthday, note)
VALUES
(9001, '测试-普通会员', 0,   1, 99.00,  10, 0, 0, 0, '测试数据-无会员价'),
(9002, '测试-黄金会员', 1000, 0, 0.00,  20, 1, 1, 1, '测试数据-有会员价，发布商品用');


-- ========================= mall-sms =========================
USE `mall-sms`;

DELETE FROM sms_member_price WHERE sku_id IN (9000101, 9000102);
DELETE FROM sms_sku_full_reduction WHERE sku_id IN (9000101, 9000102);
DELETE FROM sms_sku_ladder WHERE sku_id IN (9000101, 9000102);
DELETE FROM sms_spu_bounds WHERE spu_id IN (90001, 90002);

-- saveSpuInfo Feign 写入的优惠券数据
INSERT INTO sms_spu_bounds (id, spu_id, grow_bounds, buy_bounds, work)
VALUES (90001, 90001, 1000, 500, 0);

INSERT INTO sms_sku_ladder (id, sku_id, full_count, discount, price, add_other)
VALUES (90001, 9000101, 2, 0.90, 0.00, 1);

INSERT INTO sms_sku_full_reduction (id, sku_id, full_price, reduce_price, add_other)
VALUES (90001, 9000101, 5000.00, 200.00, 1);

INSERT INTO sms_member_price (id, sku_id, member_level_id, member_price, add_other)
VALUES (90001, 9000101, 9002, 4799.00, 1);


-- ========================= 验证查询（执行后人工核对） =========================
-- 以下 SELECT 可在各库分别执行，确认数据就绪

-- USE mall-pms;
-- -- 1) withattr：应返回 2 个分组，第一组含 2 个规格属性
-- SELECT g.attr_group_id, g.attr_group_name, a.attr_id, a.attr_name, a.attr_type
-- FROM pms_attr_group g
-- LEFT JOIN pms_attr_attrgroup_relation r ON g.attr_group_id = r.attr_group_id
-- LEFT JOIN pms_attr a ON r.attr_id = a.attr_id
-- WHERE g.catelog_id = 900111
-- ORDER BY g.sort, r.attr_sort;
--
-- -- 2) SPU 列表（含品牌/分类名 JOIN，对应 SpuInfoDao.queryPageByCondition）
-- SELECT p.id, p.spu_name, p.publish_status, c.name AS catalog_name, b.name AS brand_name
-- FROM pms_spu_info p
-- LEFT JOIN pms_category c ON p.catalog_id = c.cat_id
-- LEFT JOIN pms_brand b ON p.brand_id = b.brand_id
-- WHERE p.id IN (90001, 90002)
-- ORDER BY p.update_time DESC;
--
-- -- 3) SKU 列表
-- SELECT sku_id, sku_name, price, catalog_id, brand_id, spu_id FROM pms_sku_info WHERE spu_id = 90001;
--
-- USE mall-ums;
-- -- 4) 会员等级（spuadd 会员价）
-- SELECT id, name, priviledge_member_price FROM ums_member_level WHERE id IN (9001, 9002);
--
-- USE mall-sms;
-- -- 5) 优惠券关联
-- SELECT * FROM sms_spu_bounds WHERE spu_id = 90001;
-- SELECT * FROM sms_member_price WHERE sku_id = 9000101;


-- ========================= 前端手工测试清单 =========================
-- | 页面           | 操作                                      | 预期结果                          |
-- |----------------|-------------------------------------------|-----------------------------------|
-- | 规格参数       | 选分类「测试-智能手机」                    | 见 屏幕尺寸、运行内存               |
-- | 销售属性       | 选分类「测试-智能手机」                    | 见 颜色、版本                       |
-- | 属性分组       | 选分类「测试-智能手机」                    | 见 主体参数、网络参数               |
-- | 发布商品       | 选 900111 + 品牌9001，走完流程或查已有数据 | withattr 加载分组；save 成功        |
-- | SPU 管理       | 不筛选 / 关键字「智能手机」                | 见 90001、90002                   |
-- | SPU 管理       | 状态=新建                                  | 仅 90001                          |
-- | SPU 管理       | 状态=上架                                  | 仅 90002                          |
-- | SPU 管理       | 分类=测试-智能手机 + 品牌=测试品牌Alpha    | 两条均显示                        |
-- | SKU 管理       | 不筛选                                     | 见 9000101、9000102               |
-- | SKU 管理       | 价格 4000~5000                             | 仅 9000101                        |
-- | 会员等级       | 列表                                       | 见 9001、9002                     |
-- | 评论管理       | 列表                                       | 见测试评论                          |
