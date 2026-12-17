USE `mall-pms`;

CREATE TABLE IF NOT EXISTS `pms_attr_attrgroup_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attr_id` bigint DEFAULT NULL,
  `attr_group_id` bigint DEFAULT NULL,
  `attr_sort` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_attr` (
  `attr_id` bigint NOT NULL AUTO_INCREMENT,
  `attr_name` varchar(255) DEFAULT NULL,
  `search_type` int DEFAULT NULL,
  `icon` varchar(255) DEFAULT NULL,
  `value_select` text DEFAULT NULL,
  `attr_type` int DEFAULT NULL,
  `enable` bigint DEFAULT NULL,
  `catelog_id` bigint DEFAULT NULL,
  `show_desc` int DEFAULT NULL,
  PRIMARY KEY (`attr_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_attr_group` (
  `attr_group_id` bigint NOT NULL AUTO_INCREMENT,
  `attr_group_name` varchar(255) DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `descript` text DEFAULT NULL,
  `icon` varchar(255) DEFAULT NULL,
  `catelog_id` bigint DEFAULT NULL,
  PRIMARY KEY (`attr_group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_brand` (
  `brand_id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `logo` text DEFAULT NULL,
  `descript` text DEFAULT NULL,
  `show_status` int DEFAULT NULL,
  `first_letter` varchar(255) DEFAULT NULL,
  `sort` int DEFAULT NULL,
  PRIMARY KEY (`brand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_category_brand_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `brand_id` bigint DEFAULT NULL,
  `catelog_id` bigint DEFAULT NULL,
  `brand_name` varchar(255) DEFAULT NULL,
  `catelog_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_category` (
  `cat_id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `parent_cid` bigint DEFAULT NULL,
  `cat_level` int DEFAULT NULL,
  `show_status` int DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `icon` varchar(255) DEFAULT NULL,
  `product_unit` varchar(255) DEFAULT NULL,
  `product_count` int DEFAULT NULL,
  PRIMARY KEY (`cat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_comment_replay` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `comment_id` bigint DEFAULT NULL,
  `reply_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_product_attr_value` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `spu_id` bigint DEFAULT NULL,
  `attr_id` bigint DEFAULT NULL,
  `attr_name` varchar(255) DEFAULT NULL,
  `attr_value` text DEFAULT NULL,
  `attr_sort` int DEFAULT NULL,
  `quick_show` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_sku_images` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `img_url` text DEFAULT NULL,
  `img_sort` int DEFAULT NULL,
  `default_img` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_sku_info` (
  `sku_id` bigint NOT NULL AUTO_INCREMENT,
  `spu_id` bigint DEFAULT NULL,
  `sku_name` varchar(255) DEFAULT NULL,
  `sku_desc` varchar(255) DEFAULT NULL,
  `catalog_id` bigint DEFAULT NULL,
  `brand_id` bigint DEFAULT NULL,
  `sku_default_img` text DEFAULT NULL,
  `sku_title` varchar(255) DEFAULT NULL,
  `sku_subtitle` varchar(255) DEFAULT NULL,
  `price` decimal(18,4) DEFAULT NULL,
  `sale_count` bigint DEFAULT NULL,
  PRIMARY KEY (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_sku_sale_attr_value` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `attr_id` bigint DEFAULT NULL,
  `attr_name` varchar(255) DEFAULT NULL,
  `attr_value` text DEFAULT NULL,
  `attr_sort` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_spu_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `spu_id` bigint DEFAULT NULL,
  `spu_name` varchar(255) DEFAULT NULL,
  `member_nick_name` varchar(255) DEFAULT NULL,
  `star` int DEFAULT NULL,
  `member_ip` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `show_status` int DEFAULT NULL,
  `spu_attributes` varchar(255) DEFAULT NULL,
  `likes_count` int DEFAULT NULL,
  `reply_count` int DEFAULT NULL,
  `resources` varchar(255) DEFAULT NULL,
  `content` text DEFAULT NULL,
  `member_icon` varchar(255) DEFAULT NULL,
  `comment_type` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_spu_images` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `spu_id` bigint DEFAULT NULL,
  `img_name` text DEFAULT NULL,
  `img_url` text DEFAULT NULL,
  `img_sort` int DEFAULT NULL,
  `default_img` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_spu_info_desc` (
  `spu_id` bigint NOT NULL,
  `decript` text DEFAULT NULL,
  PRIMARY KEY (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pms_spu_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `spu_name` varchar(255) DEFAULT NULL,
  `spu_description` text DEFAULT NULL,
  `catalog_id` bigint DEFAULT NULL,
  `brand_id` bigint DEFAULT NULL,
  `weight` decimal(18,4) DEFAULT NULL,
  `publish_status` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

USE `mall-ums`;

CREATE TABLE IF NOT EXISTS `ums_growth_change_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `change_count` int DEFAULT NULL,
  `note` text DEFAULT NULL,
  `source_type` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_integration_change_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `change_count` int DEFAULT NULL,
  `note` text DEFAULT NULL,
  `source_tyoe` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_collect_spu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `spu_id` bigint DEFAULT NULL,
  `spu_name` varchar(255) DEFAULT NULL,
  `spu_img` text DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_collect_subject` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `subject_id` bigint DEFAULT NULL,
  `subject_name` varchar(255) DEFAULT NULL,
  `subject_img` text DEFAULT NULL,
  `subject_urll` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `level_id` bigint DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `nickname` varchar(255) DEFAULT NULL,
  `mobile` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `header` varchar(255) DEFAULT NULL,
  `gender` int DEFAULT NULL,
  `birth` datetime DEFAULT NULL,
  `city` varchar(255) DEFAULT NULL,
  `job` varchar(255) DEFAULT NULL,
  `sign` varchar(255) DEFAULT NULL,
  `source_type` int DEFAULT NULL,
  `integration` int DEFAULT NULL,
  `growth` int DEFAULT NULL,
  `status` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `social_uid` varchar(255) DEFAULT NULL,
  `access_token` varchar(255) DEFAULT NULL,
  `expires_in` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_level` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `growth_point` int DEFAULT NULL,
  `default_status` int DEFAULT NULL,
  `free_freight_point` decimal(18,4) DEFAULT NULL,
  `comment_growth_point` int DEFAULT NULL,
  `priviledge_free_freight` int DEFAULT NULL,
  `priviledge_member_price` int DEFAULT NULL,
  `priviledge_birthday` int DEFAULT NULL,
  `note` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `ip` varchar(255) DEFAULT NULL,
  `city` varchar(255) DEFAULT NULL,
  `login_type` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_receive_address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `post_code` varchar(255) DEFAULT NULL,
  `province` varchar(255) DEFAULT NULL,
  `city` varchar(255) DEFAULT NULL,
  `region` varchar(255) DEFAULT NULL,
  `detail_address` text DEFAULT NULL,
  `areacode` varchar(255) DEFAULT NULL,
  `default_status` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `ums_member_statistics_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `consume_amount` decimal(18,4) DEFAULT NULL,
  `coupon_amount` decimal(18,4) DEFAULT NULL,
  `order_count` int DEFAULT NULL,
  `coupon_count` int DEFAULT NULL,
  `comment_count` int DEFAULT NULL,
  `return_order_count` int DEFAULT NULL,
  `login_count` int DEFAULT NULL,
  `attend_count` int DEFAULT NULL,
  `fans_count` int DEFAULT NULL,
  `collect_product_count` int DEFAULT NULL,
  `collect_subject_count` int DEFAULT NULL,
  `collect_comment_count` int DEFAULT NULL,
  `invite_friend_count` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

USE `mall-sms`;

CREATE TABLE IF NOT EXISTS `sms_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coupon_type` int DEFAULT NULL,
  `coupon_img` text DEFAULT NULL,
  `coupon_name` varchar(255) DEFAULT NULL,
  `num` int DEFAULT NULL,
  `amount` decimal(18,4) DEFAULT NULL,
  `per_limit` int DEFAULT NULL,
  `min_point` decimal(18,4) DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `use_type` int DEFAULT NULL,
  `note` text DEFAULT NULL,
  `publish_count` int DEFAULT NULL,
  `use_count` int DEFAULT NULL,
  `receive_count` int DEFAULT NULL,
  `enable_start_time` datetime DEFAULT NULL,
  `enable_end_time` datetime DEFAULT NULL,
  `code` varchar(255) DEFAULT NULL,
  `member_level` int DEFAULT NULL,
  `publish` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_coupon_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coupon_id` bigint DEFAULT NULL,
  `member_id` bigint DEFAULT NULL,
  `member_nick_name` varchar(255) DEFAULT NULL,
  `get_type` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `use_type` int DEFAULT NULL,
  `use_time` datetime DEFAULT NULL,
  `order_id` bigint DEFAULT NULL,
  `order_sn` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_coupon_spu_category_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coupon_id` bigint DEFAULT NULL,
  `category_id` bigint DEFAULT NULL,
  `category_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_coupon_spu_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coupon_id` bigint DEFAULT NULL,
  `spu_id` bigint DEFAULT NULL,
  `spu_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_home_adv` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `pic` varchar(255) DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `status` int DEFAULT NULL,
  `click_count` int DEFAULT NULL,
  `url` text DEFAULT NULL,
  `note` text DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `publisher_id` bigint DEFAULT NULL,
  `auth_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_home_subject` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `sub_title` varchar(255) DEFAULT NULL,
  `status` int DEFAULT NULL,
  `url` text DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `img` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_home_subject_spu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `subject_id` bigint DEFAULT NULL,
  `spu_id` bigint DEFAULT NULL,
  `sort` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_member_price` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `member_level_id` bigint DEFAULT NULL,
  `member_level_name` varchar(255) DEFAULT NULL,
  `member_price` decimal(18,4) DEFAULT NULL,
  `add_other` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_seckill_promotion` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `status` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_seckill_session` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `status` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_seckill_sku_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `sku_id` bigint DEFAULT NULL,
  `session_id` bigint DEFAULT NULL,
  `subcribe_time` datetime DEFAULT NULL,
  `send_time` datetime DEFAULT NULL,
  `notice_type` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_seckill_sku_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `promotion_id` bigint DEFAULT NULL,
  `promotion_session_id` bigint DEFAULT NULL,
  `sku_id` bigint DEFAULT NULL,
  `seckill_price` decimal(18,4) DEFAULT NULL,
  `seckill_count` decimal(18,4) DEFAULT NULL,
  `seckill_limit` decimal(18,4) DEFAULT NULL,
  `seckill_sort` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_sku_full_reduction` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `full_price` decimal(18,4) DEFAULT NULL,
  `reduce_price` decimal(18,4) DEFAULT NULL,
  `add_other` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_sku_ladder` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `full_count` int DEFAULT NULL,
  `discount` decimal(18,4) DEFAULT NULL,
  `price` decimal(18,4) DEFAULT NULL,
  `add_other` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sms_spu_bounds` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `spu_id` bigint DEFAULT NULL,
  `grow_bounds` decimal(18,4) DEFAULT NULL,
  `buy_bounds` decimal(18,4) DEFAULT NULL,
  `work` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

USE `mall-wms`;

CREATE TABLE IF NOT EXISTS `wms_purchase_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `purchase_id` bigint DEFAULT NULL,
  `sku_id` bigint DEFAULT NULL,
  `sku_num` int DEFAULT NULL,
  `sku_price` decimal(18,4) DEFAULT NULL,
  `ware_id` bigint DEFAULT NULL,
  `status` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `wms_purchase` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assignee_id` bigint DEFAULT NULL,
  `assignee_name` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `priority` int DEFAULT NULL,
  `status` int DEFAULT NULL,
  `ware_id` bigint DEFAULT NULL,
  `amount` decimal(18,4) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `wms_ware_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `areacode` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `wms_ware_order_task_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `sku_name` varchar(255) DEFAULT NULL,
  `sku_num` int DEFAULT NULL,
  `task_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `wms_ware_order_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL,
  `order_sn` varchar(255) DEFAULT NULL,
  `consignee` varchar(255) DEFAULT NULL,
  `consignee_tel` varchar(255) DEFAULT NULL,
  `delivery_address` varchar(255) DEFAULT NULL,
  `order_comment` text DEFAULT NULL,
  `payment_way` int DEFAULT NULL,
  `task_status` int DEFAULT NULL,
  `order_body` text DEFAULT NULL,
  `tracking_no` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `ware_id` bigint DEFAULT NULL,
  `task_comment` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `wms_ware_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku_id` bigint DEFAULT NULL,
  `ware_id` bigint DEFAULT NULL,
  `stock` int DEFAULT NULL,
  `sku_name` varchar(255) DEFAULT NULL,
  `stock_locked` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

USE `mall-oms`;

CREATE TABLE IF NOT EXISTS `oms_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint DEFAULT NULL,
  `order_sn` varchar(255) DEFAULT NULL,
  `coupon_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `member_username` varchar(255) DEFAULT NULL,
  `total_amount` decimal(18,4) DEFAULT NULL,
  `pay_amount` decimal(18,4) DEFAULT NULL,
  `freight_amount` decimal(18,4) DEFAULT NULL,
  `promotion_amount` decimal(18,4) DEFAULT NULL,
  `integration_amount` decimal(18,4) DEFAULT NULL,
  `coupon_amount` decimal(18,4) DEFAULT NULL,
  `discount_amount` decimal(18,4) DEFAULT NULL,
  `pay_type` int DEFAULT NULL,
  `source_type` int DEFAULT NULL,
  `status` int DEFAULT NULL,
  `delivery_company` varchar(255) DEFAULT NULL,
  `delivery_sn` varchar(255) DEFAULT NULL,
  `auto_confirm_day` int DEFAULT NULL,
  `integration` int DEFAULT NULL,
  `growth` int DEFAULT NULL,
  `bill_type` int DEFAULT NULL,
  `bill_header` varchar(255) DEFAULT NULL,
  `bill_content` text DEFAULT NULL,
  `bill_receiver_phone` varchar(255) DEFAULT NULL,
  `bill_receiver_email` varchar(255) DEFAULT NULL,
  `receiver_name` varchar(255) DEFAULT NULL,
  `receiver_phone` varchar(255) DEFAULT NULL,
  `receiver_post_code` varchar(255) DEFAULT NULL,
  `receiver_province` varchar(255) DEFAULT NULL,
  `receiver_city` varchar(255) DEFAULT NULL,
  `receiver_region` varchar(255) DEFAULT NULL,
  `receiver_detail_address` text DEFAULT NULL,
  `note` text DEFAULT NULL,
  `confirm_status` int DEFAULT NULL,
  `delete_status` int DEFAULT NULL,
  `use_integration` int DEFAULT NULL,
  `payment_time` datetime DEFAULT NULL,
  `delivery_time` datetime DEFAULT NULL,
  `receive_time` datetime DEFAULT NULL,
  `comment_time` datetime DEFAULT NULL,
  `modify_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL,
  `order_sn` varchar(255) DEFAULT NULL,
  `spu_id` bigint DEFAULT NULL,
  `spu_name` varchar(255) DEFAULT NULL,
  `spu_pic` varchar(255) DEFAULT NULL,
  `spu_brand` varchar(255) DEFAULT NULL,
  `category_id` bigint DEFAULT NULL,
  `sku_id` bigint DEFAULT NULL,
  `sku_name` varchar(255) DEFAULT NULL,
  `sku_pic` varchar(255) DEFAULT NULL,
  `sku_price` decimal(18,4) DEFAULT NULL,
  `sku_quantity` int DEFAULT NULL,
  `sku_attrs_vals` varchar(255) DEFAULT NULL,
  `promotion_amount` decimal(18,4) DEFAULT NULL,
  `coupon_amount` decimal(18,4) DEFAULT NULL,
  `integration_amount` decimal(18,4) DEFAULT NULL,
  `real_amount` decimal(18,4) DEFAULT NULL,
  `gift_integration` int DEFAULT NULL,
  `gift_growth` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_order_operate_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL,
  `operate_man` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `order_status` int DEFAULT NULL,
  `note` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_order_return_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL,
  `sku_id` bigint DEFAULT NULL,
  `order_sn` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `member_username` varchar(255) DEFAULT NULL,
  `return_amount` decimal(18,4) DEFAULT NULL,
  `return_name` varchar(255) DEFAULT NULL,
  `return_phone` varchar(255) DEFAULT NULL,
  `status` int DEFAULT NULL,
  `handle_time` datetime DEFAULT NULL,
  `sku_img` text DEFAULT NULL,
  `sku_name` varchar(255) DEFAULT NULL,
  `sku_brand` varchar(255) DEFAULT NULL,
  `sku_attrs_vals` varchar(255) DEFAULT NULL,
  `sku_count` int DEFAULT NULL,
  `sku_price` decimal(18,4) DEFAULT NULL,
  `sku_real_price` decimal(18,4) DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `description述` text DEFAULT NULL,
  `desc_pics` varchar(255) DEFAULT NULL,
  `handle_note` text DEFAULT NULL,
  `handle_man` varchar(255) DEFAULT NULL,
  `receive_man` varchar(255) DEFAULT NULL,
  `receive_time` datetime DEFAULT NULL,
  `receive_note` text DEFAULT NULL,
  `receive_phone` varchar(255) DEFAULT NULL,
  `company_address` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_order_return_reason` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `status` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_order_setting` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flash_order_overtime` int DEFAULT NULL,
  `normal_order_overtime` int DEFAULT NULL,
  `confirm_overtime` int DEFAULT NULL,
  `finish_overtime` int DEFAULT NULL,
  `comment_overtime` int DEFAULT NULL,
  `member_level` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_payment_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_sn` varchar(255) DEFAULT NULL,
  `order_id` bigint DEFAULT NULL,
  `alipay_trade_no` varchar(255) DEFAULT NULL,
  `total_amount` decimal(18,4) DEFAULT NULL,
  `subject` varchar(255) DEFAULT NULL,
  `payment_status` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `confirm_time` datetime DEFAULT NULL,
  `callback_content` text DEFAULT NULL,
  `callback_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `oms_refund_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_return_id` bigint DEFAULT NULL,
  `refund` decimal(18,4) DEFAULT NULL,
  `refund_sn` varchar(255) DEFAULT NULL,
  `refund_status` int DEFAULT NULL,
  `refund_channel` int DEFAULT NULL,
  `refund_content` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
