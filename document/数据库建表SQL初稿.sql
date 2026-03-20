-- 闪电仓业务管理系统数据库建表 SQL 初稿
-- 建议数据库版本：MySQL 8.0

CREATE DATABASE IF NOT EXISTS `lightning_wms`
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE `lightning_wms`;

SET NAMES utf8mb4;

-- =========================
-- 1. 系统权限模块
-- =========================

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT '密码密文',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '账号状态：1启用 0停用',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  UNIQUE KEY `uk_sys_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `data_scope` VARCHAR(32) NOT NULL DEFAULT 'SELF' COMMENT '数据范围',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_code` (`role_code`),
  UNIQUE KEY `uk_sys_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `menu_type` VARCHAR(16) NOT NULL COMMENT '菜单类型 MENU/BUTTON',
  `path` VARCHAR(100) DEFAULT NULL COMMENT '前端路由',
  `component` VARCHAR(150) DEFAULT NULL COMMENT '组件路径',
  `perms` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
  `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `visible` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否显示',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_menu_perms` (`perms`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS `sys_role_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

CREATE TABLE IF NOT EXISTS `sys_dict_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dict_name` VARCHAR(50) NOT NULL COMMENT '字典名称',
  `dict_code` VARCHAR(50) NOT NULL COMMENT '字典编码',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dict_type_code` (`dict_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS `sys_dict_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dict_type_code` VARCHAR(50) NOT NULL COMMENT '字典编码',
  `label` VARCHAR(50) NOT NULL COMMENT '显示文本',
  `value` VARCHAR(50) NOT NULL COMMENT '字典值',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_sys_dict_data_type` (`dict_type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_key` VARCHAR(100) NOT NULL COMMENT '参数键',
  `config_value` VARCHAR(255) NOT NULL COMMENT '参数值',
  `config_name` VARCHAR(100) NOT NULL COMMENT '参数名称',
  `config_type` VARCHAR(20) NOT NULL DEFAULT 'SYSTEM' COMMENT '参数类型',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

CREATE TABLE IF NOT EXISTS `sys_oper_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `module_name` VARCHAR(50) NOT NULL COMMENT '模块名称',
  `business_type` VARCHAR(32) NOT NULL COMMENT '业务类型',
  `business_id` BIGINT DEFAULT NULL COMMENT '业务主键',
  `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
  `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求地址',
  `request_param` TEXT COMMENT '请求参数',
  `response_data` LONGTEXT COMMENT '响应数据',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `operate_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_oper_log_module_time` (`module_name`, `operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS `sys_login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `login_status` VARCHAR(16) NOT NULL COMMENT '登录状态',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
  `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
  `message` VARCHAR(255) DEFAULT NULL COMMENT '描述信息',
  `login_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_login_log_username_time` (`username`, `login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- =========================
-- 2. 商品与仓储基础模块
-- =========================

CREATE TABLE IF NOT EXISTS `prod_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父分类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `category_code` VARCHAR(50) NOT NULL COMMENT '分类编码',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_prod_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

CREATE TABLE IF NOT EXISTS `prod_supplier` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
  `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_prod_supplier_code` (`supplier_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

CREATE TABLE IF NOT EXISTS `prod_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `sku_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
  `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `short_name` VARCHAR(50) DEFAULT NULL COMMENT '简称',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `supplier_id` BIGINT DEFAULT NULL COMMENT '供应商ID',
  `barcode` VARCHAR(50) DEFAULT NULL COMMENT '条码',
  `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格',
  `unit` VARCHAR(20) NOT NULL COMMENT '单位',
  `shelf_life_days` INT NOT NULL DEFAULT 0 COMMENT '保质期天数',
  `purchase_price` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '采购价',
  `sale_price` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '销售价',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_prod_product_sku` (`sku_code`),
  UNIQUE KEY `uk_prod_product_barcode` (`barcode`),
  KEY `idx_prod_product_category` (`category_id`),
  KEY `idx_prod_product_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE IF NOT EXISTS `wh_warehouse` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_code` VARCHAR(50) NOT NULL COMMENT '仓库编码',
  `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
  `manager_name` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wh_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

CREATE TABLE IF NOT EXISTS `wh_location` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `location_code` VARCHAR(50) NOT NULL COMMENT '库位编码',
  `area_code` VARCHAR(50) DEFAULT NULL COMMENT '库区编码',
  `location_type` VARCHAR(20) DEFAULT NULL COMMENT '库位类型',
  `capacity_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '容量',
  `capacity_unit` VARCHAR(20) DEFAULT NULL COMMENT '容量单位',
  `status` VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT '库位状态',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wh_location_code` (`warehouse_id`, `location_code`),
  KEY `idx_wh_location_area` (`warehouse_id`, `area_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库位表';

-- =========================
-- 3. 库存模块
-- =========================

CREATE TABLE IF NOT EXISTS `inv_stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `location_id` BIGINT NOT NULL COMMENT '库位ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `qty_on_hand` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '现存量',
  `qty_locked` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '锁定量',
  `qty_available` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '可用量',
  `safety_stock` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '安全库存',
  `last_in_time` DATETIME DEFAULT NULL COMMENT '最后入库时间',
  `last_out_time` DATETIME DEFAULT NULL COMMENT '最后出库时间',
  `version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inv_stock_unique` (`warehouse_id`, `location_id`, `product_id`),
  KEY `idx_inv_stock_product` (`product_id`),
  KEY `idx_inv_stock_warning` (`qty_available`, `safety_stock`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='当前库存表';

CREATE TABLE IF NOT EXISTS `inv_stock_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `record_no` VARCHAR(50) NOT NULL COMMENT '流水号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `location_id` BIGINT NOT NULL COMMENT '库位ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `biz_type` VARCHAR(32) NOT NULL COMMENT '业务类型',
  `biz_no` VARCHAR(50) NOT NULL COMMENT '业务单号',
  `change_type` VARCHAR(16) NOT NULL COMMENT '变化类型',
  `qty_before` DECIMAL(12,3) NOT NULL COMMENT '变化前数量',
  `qty_change` DECIMAL(12,3) NOT NULL COMMENT '变化数量',
  `qty_after` DECIMAL(12,3) NOT NULL COMMENT '变化后数量',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operate_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inv_stock_record_no` (`record_no`),
  KEY `idx_inv_stock_record_product_time` (`product_id`, `operate_time`),
  KEY `idx_inv_stock_record_biz` (`biz_type`, `biz_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存流水表';

CREATE TABLE IF NOT EXISTS `inv_adjust_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `adjust_no` VARCHAR(50) NOT NULL COMMENT '调整单号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `adjust_type` VARCHAR(16) NOT NULL COMMENT '调整类型',
  `status` VARCHAR(32) NOT NULL COMMENT '状态',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '调整原因',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `approve_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `approve_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inv_adjust_order_no` (`adjust_no`),
  KEY `idx_inv_adjust_order_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调整单表';

CREATE TABLE IF NOT EXISTS `inv_adjust_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `adjust_order_id` BIGINT NOT NULL COMMENT '调整单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `location_id` BIGINT NOT NULL COMMENT '库位ID',
  `qty_before` DECIMAL(12,3) NOT NULL COMMENT '调整前数量',
  `qty_adjust` DECIMAL(12,3) NOT NULL COMMENT '调整数量',
  `qty_after` DECIMAL(12,3) NOT NULL COMMENT '调整后数量',
  PRIMARY KEY (`id`),
  KEY `idx_inv_adjust_item_order` (`adjust_order_id`),
  KEY `idx_inv_adjust_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存调整明细表';

CREATE TABLE IF NOT EXISTS `inv_alert_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `location_id` BIGINT DEFAULT NULL COMMENT '库位ID',
  `alert_type` VARCHAR(20) NOT NULL COMMENT '预警类型',
  `current_qty` DECIMAL(12,3) NOT NULL COMMENT '当前数量',
  `safety_stock` DECIMAL(12,3) NOT NULL COMMENT '安全库存',
  `alert_status` VARCHAR(20) NOT NULL COMMENT '处理状态',
  `alert_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
  `process_by` BIGINT DEFAULT NULL COMMENT '处理人',
  `process_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_inv_alert_status_time` (`alert_status`, `alert_time`),
  KEY `idx_inv_alert_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';

-- =========================
-- 4. 采购与入库模块
-- =========================

CREATE TABLE IF NOT EXISTS `pur_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` VARCHAR(50) NOT NULL COMMENT '采购单号',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `status` VARCHAR(32) NOT NULL COMMENT '采购单状态',
  `expected_arrival_date` DATE DEFAULT NULL COMMENT '预计到货日期',
  `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `reviewer_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
  `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pur_order_no` (`order_no`),
  KEY `idx_pur_order_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单主表';

CREATE TABLE IF NOT EXISTS `pur_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `pur_order_id` BIGINT NOT NULL COMMENT '采购单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `plan_qty` DECIMAL(12,3) NOT NULL COMMENT '计划采购数量',
  `received_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '已到货数量',
  `unit_price` DECIMAL(12,2) NOT NULL COMMENT '采购单价',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '金额',
  PRIMARY KEY (`id`),
  KEY `idx_pur_order_item_order` (`pur_order_id`),
  KEY `idx_pur_order_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';

CREATE TABLE IF NOT EXISTS `pur_inbound_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inbound_no` VARCHAR(50) NOT NULL COMMENT '入库单号',
  `pur_order_id` BIGINT NOT NULL COMMENT '采购单ID',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `status` VARCHAR(32) NOT NULL COMMENT '入库状态',
  `arrival_time` DATETIME DEFAULT NULL COMMENT '到货时间',
  `inbound_time` DATETIME DEFAULT NULL COMMENT '入库时间',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pur_inbound_order_no` (`inbound_no`),
  KEY `idx_pur_inbound_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单主表';

CREATE TABLE IF NOT EXISTS `pur_inbound_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inbound_order_id` BIGINT NOT NULL COMMENT '入库单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `location_id` BIGINT NOT NULL COMMENT '库位ID',
  `plan_qty` DECIMAL(12,3) NOT NULL COMMENT '计划数量',
  `actual_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '实际到货数量',
  `qualified_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '合格数量',
  `reject_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '拒收数量',
  PRIMARY KEY (`id`),
  KEY `idx_pur_inbound_item_order` (`inbound_order_id`),
  KEY `idx_pur_inbound_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细表';

-- =========================
-- 5. 销售订单、波次、拣货、出库模块
-- =========================

CREATE TABLE IF NOT EXISTS `so_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
  `source_type` VARCHAR(20) NOT NULL COMMENT '订单来源',
  `warehouse_id` BIGINT NOT NULL COMMENT '履约仓库ID',
  `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人',
  `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `delivery_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
  `delivery_time_slot` VARCHAR(50) DEFAULT NULL COMMENT '配送时间段',
  `priority_level` TINYINT NOT NULL DEFAULT 2 COMMENT '优先级',
  `status` VARCHAR(32) NOT NULL COMMENT '订单状态',
  `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
  `total_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '订单总数量',
  `lock_status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '锁库状态',
  `exception_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '异常标记',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_so_order_no` (`order_no`),
  KEY `idx_so_order_status_time` (`status`, `create_time`),
  KEY `idx_so_order_warehouse` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单主表';

CREATE TABLE IF NOT EXISTS `so_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `so_order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `order_qty` DECIMAL(12,3) NOT NULL COMMENT '下单数量',
  `allocated_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '分配数量',
  `picked_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '已拣数量',
  `shipped_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '已出库数量',
  `unit_price` DECIMAL(12,2) NOT NULL COMMENT '单价',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '金额',
  PRIMARY KEY (`id`),
  KEY `idx_so_order_item_order_product` (`so_order_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

CREATE TABLE IF NOT EXISTS `so_order_exception` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `so_order_id` BIGINT NOT NULL COMMENT '订单ID',
  `exception_type` VARCHAR(32) NOT NULL COMMENT '异常类型',
  `exception_desc` VARCHAR(255) DEFAULT NULL COMMENT '异常说明',
  `status` VARCHAR(20) NOT NULL COMMENT '处理状态',
  `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
  `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_so_order_exception_order` (`so_order_id`),
  KEY `idx_so_order_exception_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常订单表';

CREATE TABLE IF NOT EXISTS `wave_batch` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `wave_no` VARCHAR(50) NOT NULL COMMENT '波次号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `wave_rule` VARCHAR(100) DEFAULT NULL COMMENT '波次规则',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `sku_count` INT NOT NULL DEFAULT 0 COMMENT '商品种数',
  `status` VARCHAR(32) NOT NULL COMMENT '波次状态',
  `release_time` DATETIME DEFAULT NULL COMMENT '下发时间',
  `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wave_batch_no` (`wave_no`),
  KEY `idx_wave_batch_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='波次表';

CREATE TABLE IF NOT EXISTS `wave_order_rel` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `wave_id` BIGINT NOT NULL COMMENT '波次ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wave_order_rel` (`wave_id`, `order_id`),
  KEY `idx_wave_order_rel_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='波次订单关联表';

CREATE TABLE IF NOT EXISTS `out_pick_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` VARCHAR(50) NOT NULL COMMENT '任务号',
  `wave_id` BIGINT NOT NULL COMMENT '波次ID',
  `assignee_id` BIGINT DEFAULT NULL COMMENT '执行人ID',
  `status` VARCHAR(32) NOT NULL COMMENT '任务状态',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `total_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '任务总数量',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_out_pick_task_no` (`task_no`),
  KEY `idx_out_pick_task_status_assignee` (`status`, `assignee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拣货任务表';

CREATE TABLE IF NOT EXISTS `out_pick_task_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT NOT NULL COMMENT '任务ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `location_id` BIGINT NOT NULL COMMENT '库位ID',
  `should_pick_qty` DECIMAL(12,3) NOT NULL COMMENT '应拣数量',
  `actual_pick_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '实拣数量',
  `shortage_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '缺货数量',
  `status` VARCHAR(20) NOT NULL COMMENT '明细状态',
  PRIMARY KEY (`id`),
  KEY `idx_out_pick_task_item_task` (`task_id`),
  KEY `idx_out_pick_task_item_order` (`order_id`),
  KEY `idx_out_pick_task_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拣货任务明细表';

CREATE TABLE IF NOT EXISTS `out_outbound_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `outbound_no` VARCHAR(50) NOT NULL COMMENT '出库单号',
  `wave_id` BIGINT NOT NULL COMMENT '波次ID',
  `review_status` VARCHAR(20) NOT NULL COMMENT '复核状态',
  `outbound_status` VARCHAR(20) NOT NULL COMMENT '出库状态',
  `reviewer_id` BIGINT DEFAULT NULL COMMENT '复核人ID',
  `review_time` DATETIME DEFAULT NULL COMMENT '复核时间',
  `outbound_time` DATETIME DEFAULT NULL COMMENT '出库时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_out_outbound_order_no` (`outbound_no`),
  KEY `idx_out_outbound_status_time` (`outbound_status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单主表';

CREATE TABLE IF NOT EXISTS `out_outbound_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `outbound_order_id` BIGINT NOT NULL COMMENT '出库单ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `should_out_qty` DECIMAL(12,3) NOT NULL COMMENT '应出数量',
  `actual_out_qty` DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '实出数量',
  PRIMARY KEY (`id`),
  KEY `idx_out_outbound_item_order` (`outbound_order_id`),
  KEY `idx_out_outbound_item_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细表';

-- =========================
-- 6. 说明
-- =========================
-- 1. 当前脚本为一期初稿，后续可继续补充初始化数据。
-- 2. 当前未创建强外键约束，避免开发测试阶段批量导入受限。
-- 3. 若进入正式部署阶段，建议补充管理员账号、角色、菜单和字典初始化脚本。
