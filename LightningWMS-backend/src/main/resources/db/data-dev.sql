DELETE FROM `out_outbound_order`;
DELETE FROM `out_outbound_order_item`;
DELETE FROM `out_pick_task`;
DELETE FROM `out_pick_task_item`;
DELETE FROM `wave_batch`;
DELETE FROM `so_order`;
DELETE FROM `so_order_item`;
DELETE FROM `pur_order_item`;
DELETE FROM `pur_inbound_order_item`;
DELETE FROM `pur_inbound_order`;
DELETE FROM `pur_order`;
DELETE FROM `inv_stock_record`;
DELETE FROM `inv_stock`;
DELETE FROM `wh_location`;
DELETE FROM `wh_area`;
DELETE FROM `wh_warehouse`;
DELETE FROM `prod_product`;
DELETE FROM `prod_category`;
DELETE FROM `sys_sms_code`;
DELETE FROM `sys_config`;
DELETE FROM `sys_dict_data`;
DELETE FROM `sys_dict_type`;
DELETE FROM `sys_role_menu`;
DELETE FROM `sys_menu`;
DELETE FROM `sys_user_role`;
DELETE FROM `sys_role`;
DELETE FROM `sys_user`;

INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `status`, `data_scope`, `create_by`, `remark`)
VALUES
  (1, 'ADMIN', '系统管理员', 1, 'ALL', 1, '开发环境初始化角色'),
  (2, 'MANAGER', '仓库主管', 1, 'ALL', 1, '开发环境初始化角色'),
  (3, 'PURCHASER', '采购入库员', 1, 'SELF', 1, '开发环境初始化角色'),
  (4, 'PICKER', '拣货出库员', 1, 'SELF', 1, '开发环境初始化角色');

INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `status`, `last_login_time`, `create_by`, `remark`)
VALUES
  (1, 'admin', '123456', '系统管理员', '13800000000', 'admin@lightningwms.local', 1, NOW(), 1, '默认管理员'),
  (2, 'manager', '123456', '仓库主管', '13800000001', 'manager@lightningwms.local', 1, NOW(), 1, '默认主管'),
  (3, 'purchaser', '123456', '采购入库员', '13800000002', 'purchaser@lightningwms.local', 1, NOW(), 1, '默认采购入库员'),
  (4, 'picker', '123456', '拣货出库员', '13800000003', 'picker@lightningwms.local', 1, NOW(), 1, '默认拣货出库员');

INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`)
VALUES
  (1, 1, 1),
  (2, 2, 2),
  (3, 3, 3),
  (4, 4, 4);

INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `perms`, `icon`, `sort_no`, `status`, `create_by`, `remark`)
VALUES
  (1, 0, '工作台', 'MENU', '/dashboard', '@/views/dashboard/index.vue', 'dashboard:view', 'el-icon-data-analysis', 1, 1, 1, '系统菜单'),
  (2, 0, '系统管理', 'MENU', '/system', '@/layout', 'system:view', 'el-icon-setting', 2, 1, 1, '系统菜单'),
  (3, 2, '用户管理', 'MENU', '/system/user', '@/views/system/user/index.vue', 'system:user:view', 'el-icon-user', 1, 1, 1, '系统菜单'),
  (4, 2, '角色管理', 'MENU', '/system/role', '@/views/system/role/index.vue', 'system:role:view', 'el-icon-s-custom', 2, 1, 1, '系统菜单'),
  (8, 2, '操作日志', 'MENU', '/system/oper-log', '@/views/system/oper-log/index.vue', 'system:oper-log:view', 'el-icon-document', 6, 1, 1, '系统菜单'),
  (9, 2, '登录日志', 'MENU', '/system/login-log', '@/views/system/login-log/index.vue', 'system:login-log:view', 'el-icon-notebook-2', 7, 1, 1, '系统菜单'),
  (10, 0, '商品中心', 'MENU', '/product', '@/layout', 'product:view', 'el-icon-goods', 3, 1, 1, '系统菜单'),
  (11, 10, '商品管理', 'MENU', '/product/goods', '@/views/product/goods/index.vue', 'product:goods:view', 'el-icon-goods', 1, 1, 1, '系统菜单'),
  (65, 10, '分类管理', 'MENU', '/product/category', '@/views/product/category/index.vue', 'product:category:view', 'el-icon-collection-tag', 2, 1, 1, '系统菜单'),
  (12, 0, '库位库存', 'MENU', '/inventory', '@/layout', 'inventory:view', 'el-icon-box', 4, 1, 1, '系统菜单'),
  (13, 12, '库存总览', 'MENU', '/inventory/stock', '@/views/inventory/stock/index.vue', 'inventory:stock:view', 'el-icon-box', 1, 1, 1, '系统菜单'),
  (70, 12, '仓库管理', 'MENU', '/inventory/warehouse', '@/views/inventory/warehouse/index.vue', 'inventory:warehouse:view', 'el-icon-house', 2, 1, 1, '系统菜单'),
  (61, 12, '库位管理', 'MENU', '/inventory/location', '@/views/inventory/location/index.vue', 'inventory:location:view', 'el-icon-office-building', 3, 1, 1, '系统菜单'),
  (14, 0, '采购入库', 'MENU', '/purchase', '@/layout', 'purchase:view', 'el-icon-shopping-cart-full', 5, 1, 1, '系统菜单'),
  (15, 14, '采购单管理', 'MENU', '/purchase/order', '@/views/purchase/order/index.vue', 'purchase:order:view', 'el-icon-tickets', 1, 1, 1, '系统菜单'),
  (16, 0, '订单波次', 'MENU', '/order', '@/layout', 'order:view', 'el-icon-s-order', 6, 1, 1, '系统菜单'),
  (17, 16, '订单列表', 'MENU', '/order/list', '@/views/order/list/index.vue', 'order:list:view', 'el-icon-s-order', 1, 1, 1, '系统菜单'),
  (18, 16, '波次管理', 'MENU', '/order/wave', '@/views/order/wave/index.vue', 'order:wave:view', 'el-icon-set-up', 2, 1, 1, '系统菜单'),
  (19, 0, '拣货出库', 'MENU', '/outbound', '@/layout', 'outbound:view', 'el-icon-truck', 7, 1, 1, '系统菜单'),
  (20, 19, '拣货任务', 'MENU', '/outbound/task', '@/views/outbound/task/index.vue', 'outbound:task:view', 'el-icon-truck', 1, 1, 1, '系统菜单'),
  (21, 19, '出库复核', 'MENU', '/outbound/review', '@/views/outbound/review/index.vue', 'outbound:review:view', 'el-icon-finished', 2, 1, 1, '系统菜单'),
  (22, 19, '出库记录', 'MENU', '/outbound/record', '@/views/outbound/record/index.vue', 'outbound:record:view', 'el-icon-document-copy', 3, 1, 1, '系统菜单'),
  (23, 0, '数据分析', 'MENU', '/analysis', '@/layout', 'analysis:view', 'el-icon-pie-chart', 8, 1, 1, '系统菜单'),
  (24, 23, '分析看板', 'MENU', '/analysis/overview', '@/views/analysis/overview/index.vue', 'analysis:overview:view', 'el-icon-pie-chart', 1, 1, 1, '系统菜单'),
  (74, 0, '个人中心', 'MENU', '/profile', '@/views/profile/index.vue', 'profile:view', 'el-icon-user', 9, 1, 1, '系统菜单'),
  (25, 3, '新增用户', 'BUTTON', NULL, NULL, 'system:user:create', NULL, 1, 1, 1, '按钮权限'),
  (26, 3, '编辑用户', 'BUTTON', NULL, NULL, 'system:user:update', NULL, 2, 1, 1, '按钮权限'),
  (27, 3, '用户状态', 'BUTTON', NULL, NULL, 'system:user:status', NULL, 3, 1, 1, '按钮权限'),
  (28, 4, '新增角色', 'BUTTON', NULL, NULL, 'system:role:create', NULL, 1, 1, 1, '按钮权限'),
  (29, 4, '编辑角色', 'BUTTON', NULL, NULL, 'system:role:update', NULL, 2, 1, 1, '按钮权限'),
  (30, 4, '角色状态', 'BUTTON', NULL, NULL, 'system:role:status', NULL, 3, 1, 1, '按钮权限'),
  (31, 4, '分配角色菜单', 'BUTTON', NULL, NULL, 'system:role:menu', NULL, 4, 1, 1, '按钮权限'),
  (41, 11, '新增商品', 'BUTTON', NULL, NULL, 'product:goods:create', NULL, 1, 1, 1, '按钮权限'),
  (42, 11, '编辑商品', 'BUTTON', NULL, NULL, 'product:goods:update', NULL, 2, 1, 1, '按钮权限'),
  (43, 11, '商品状态', 'BUTTON', NULL, NULL, 'product:goods:status', NULL, 3, 1, 1, '按钮权限'),
  (66, 65, '新增商品分类', 'BUTTON', NULL, NULL, 'product:category:create', NULL, 1, 1, 1, '按钮权限'),
  (67, 65, '编辑商品分类', 'BUTTON', NULL, NULL, 'product:category:update', NULL, 2, 1, 1, '按钮权限'),
  (68, 65, '商品分类状态', 'BUTTON', NULL, NULL, 'product:category:status', NULL, 3, 1, 1, '按钮权限'),
  (44, 15, '新增采购单', 'BUTTON', NULL, NULL, 'purchase:order:create', NULL, 1, 1, 1, '按钮权限'),
  (45, 15, '编辑采购单', 'BUTTON', NULL, NULL, 'purchase:order:update', NULL, 2, 1, 1, '按钮权限'),
  (46, 15, '采购状态推进', 'BUTTON', NULL, NULL, 'purchase:order:status', NULL, 3, 1, 1, '按钮权限'),
  (47, 15, '采购确认入库', 'BUTTON', NULL, NULL, 'purchase:order:inbound', NULL, 4, 1, 1, '按钮权限'),
  (48, 17, '新增订单', 'BUTTON', NULL, NULL, 'order:list:create', NULL, 1, 1, 1, '按钮权限'),
  (49, 17, '编辑订单', 'BUTTON', NULL, NULL, 'order:list:update', NULL, 2, 1, 1, '按钮权限'),
  (50, 17, '订单状态推进', 'BUTTON', NULL, NULL, 'order:list:status', NULL, 3, 1, 1, '按钮权限'),
  (51, 18, '新增波次', 'BUTTON', NULL, NULL, 'order:wave:create', NULL, 1, 1, 1, '按钮权限'),
  (52, 18, '编辑波次', 'BUTTON', NULL, NULL, 'order:wave:update', NULL, 2, 1, 1, '按钮权限'),
  (53, 18, '波次状态推进', 'BUTTON', NULL, NULL, 'order:wave:status', NULL, 3, 1, 1, '按钮权限'),
  (54, 20, '领取拣货任务', 'BUTTON', NULL, NULL, 'outbound:task:receive', NULL, 1, 1, 1, '按钮权限'),
  (55, 20, '开始拣货任务', 'BUTTON', NULL, NULL, 'outbound:task:start', NULL, 2, 1, 1, '按钮权限'),
  (56, 20, '完成拣货任务', 'BUTTON', NULL, NULL, 'outbound:task:finish', NULL, 3, 1, 1, '按钮权限'),
  (57, 21, '生成出库单', 'BUTTON', NULL, NULL, 'outbound:review:create', NULL, 1, 1, 1, '按钮权限'),
  (58, 21, '执行出库复核', 'BUTTON', NULL, NULL, 'outbound:review:review', NULL, 2, 1, 1, '按钮权限'),
  (59, 21, '确认出库', 'BUTTON', NULL, NULL, 'outbound:review:confirm', NULL, 3, 1, 1, '按钮权限'),
  (60, 3, '分配用户角色', 'BUTTON', NULL, NULL, 'system:user:role', NULL, 4, 1, 1, '按钮权限'),
  (62, 61, '新增库位', 'BUTTON', NULL, NULL, 'inventory:location:create', NULL, 1, 1, 1, '按钮权限'),
  (63, 61, '编辑库位', 'BUTTON', NULL, NULL, 'inventory:location:update', NULL, 2, 1, 1, '按钮权限'),
  (64, 61, '库位状态', 'BUTTON', NULL, NULL, 'inventory:location:status', NULL, 3, 1, 1, '按钮权限'),
  (69, 13, '设置安全库存', 'BUTTON', NULL, NULL, 'inventory:stock:update', NULL, 1, 1, 1, '按钮权限'),
  (71, 70, '新增仓库', 'BUTTON', NULL, NULL, 'inventory:warehouse:create', NULL, 1, 1, 1, '按钮权限'),
  (72, 70, '编辑仓库', 'BUTTON', NULL, NULL, 'inventory:warehouse:update', NULL, 2, 1, 1, '按钮权限'),
  (73, 70, '仓库状态', 'BUTTON', NULL, NULL, 'inventory:warehouse:status', NULL, 3, 1, 1, '按钮权限');

INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `create_by`, `remark`)
VALUES
  (1, 1, 1, 1, '管理员菜单'),
  (2, 1, 2, 1, '管理员菜单'),
  (3, 1, 3, 1, '管理员菜单'),
  (4, 1, 4, 1, '管理员菜单'),
  (8, 1, 8, 1, '管理员菜单'),
  (9, 1, 9, 1, '管理员菜单'),
  (10, 1, 10, 1, '管理员菜单'),
  (11, 1, 11, 1, '管理员菜单'),
  (128, 1, 65, 1, '管理员菜单'),
  (12, 1, 12, 1, '管理员菜单'),
  (143, 1, 70, 1, '管理员菜单'),
  (13, 1, 13, 1, '管理员菜单'),
  (116, 1, 61, 1, '管理员菜单'),
  (14, 1, 14, 1, '管理员菜单'),
  (15, 1, 15, 1, '管理员菜单'),
  (16, 1, 16, 1, '管理员菜单'),
  (17, 1, 17, 1, '管理员菜单'),
  (18, 1, 18, 1, '管理员菜单'),
  (19, 1, 19, 1, '管理员菜单'),
  (20, 1, 20, 1, '管理员菜单'),
  (21, 1, 21, 1, '管理员菜单'),
  (22, 1, 22, 1, '管理员菜单'),
  (23, 1, 23, 1, '管理员菜单'),
  (24, 1, 24, 1, '管理员菜单'),
  (151, 1, 74, 1, '管理员菜单'),
  (25, 2, 1, 1, '主管菜单'),
  (26, 2, 10, 1, '主管菜单'),
  (27, 2, 11, 1, '主管菜单'),
  (129, 2, 65, 1, '主管菜单'),
  (28, 2, 12, 1, '主管菜单'),
  (144, 2, 70, 1, '主管菜单'),
  (29, 2, 13, 1, '主管菜单'),
  (117, 2, 61, 1, '主管菜单'),
  (30, 2, 14, 1, '主管菜单'),
  (31, 2, 15, 1, '主管菜单'),
  (32, 2, 16, 1, '主管菜单'),
  (33, 2, 17, 1, '主管菜单'),
  (34, 2, 18, 1, '主管菜单'),
  (35, 2, 19, 1, '主管菜单'),
  (36, 2, 20, 1, '主管菜单'),
  (37, 2, 21, 1, '主管菜单'),
  (38, 2, 22, 1, '主管菜单'),
  (39, 2, 23, 1, '主管菜单'),
  (40, 2, 24, 1, '主管菜单'),
  (152, 2, 74, 1, '主管菜单'),
  (41, 3, 1, 1, '采购入库员菜单'),
  (42, 3, 10, 1, '采购入库员菜单'),
  (43, 3, 11, 1, '采购入库员菜单'),
  (130, 3, 65, 1, '采购入库员菜单'),
  (44, 3, 12, 1, '采购入库员菜单'),
  (45, 3, 13, 1, '采购入库员菜单'),
  (118, 3, 61, 1, '采购入库员菜单'),
  (46, 3, 14, 1, '采购入库员菜单'),
  (47, 3, 15, 1, '采购入库员菜单'),
  (153, 3, 74, 1, '采购入库员菜单'),
  (48, 4, 1, 1, '拣货出库员菜单'),
  (49, 4, 19, 1, '拣货出库员菜单'),
  (50, 4, 20, 1, '拣货出库员菜单'),
  (154, 4, 74, 1, '拣货出库员菜单'),
  (51, 1, 25, 1, '管理员按钮权限'),
  (52, 1, 26, 1, '管理员按钮权限'),
  (53, 1, 27, 1, '管理员按钮权限'),
  (54, 1, 28, 1, '管理员按钮权限'),
  (55, 1, 29, 1, '管理员按钮权限'),
  (56, 1, 30, 1, '管理员按钮权限'),
  (57, 1, 31, 1, '管理员按钮权限'),
  (67, 1, 41, 1, '管理员按钮权限'),
  (68, 1, 42, 1, '管理员按钮权限'),
  (69, 1, 43, 1, '管理员按钮权限'),
  (131, 1, 66, 1, '管理员按钮权限'),
  (132, 1, 67, 1, '管理员按钮权限'),
  (133, 1, 68, 1, '管理员按钮权限'),
  (70, 1, 44, 1, '管理员按钮权限'),
  (71, 1, 45, 1, '管理员按钮权限'),
  (72, 1, 46, 1, '管理员按钮权限'),
  (73, 1, 47, 1, '管理员按钮权限'),
  (74, 1, 48, 1, '管理员按钮权限'),
  (75, 1, 49, 1, '管理员按钮权限'),
  (76, 1, 50, 1, '管理员按钮权限'),
  (77, 1, 51, 1, '管理员按钮权限'),
  (78, 1, 52, 1, '管理员按钮权限'),
  (79, 1, 53, 1, '管理员按钮权限'),
  (80, 1, 54, 1, '管理员按钮权限'),
  (81, 1, 55, 1, '管理员按钮权限'),
  (82, 1, 56, 1, '管理员按钮权限'),
  (83, 1, 57, 1, '管理员按钮权限'),
  (84, 1, 58, 1, '管理员按钮权限'),
  (85, 1, 59, 1, '管理员按钮权限'),
  (119, 1, 62, 1, '管理员按钮权限'),
  (120, 1, 63, 1, '管理员按钮权限'),
  (121, 1, 64, 1, '管理员按钮权限'),
  (140, 1, 69, 1, '管理员按钮权限'),
  (145, 1, 71, 1, '管理员按钮权限'),
  (146, 1, 72, 1, '管理员按钮权限'),
  (147, 1, 73, 1, '管理员按钮权限'),
  (86, 2, 41, 1, '主管按钮权限'),
  (87, 2, 42, 1, '主管按钮权限'),
  (88, 2, 43, 1, '主管按钮权限'),
  (134, 2, 66, 1, '主管按钮权限'),
  (135, 2, 67, 1, '主管按钮权限'),
  (136, 2, 68, 1, '主管按钮权限'),
  (89, 2, 44, 1, '主管按钮权限'),
  (90, 2, 45, 1, '主管按钮权限'),
  (91, 2, 46, 1, '主管按钮权限'),
  (92, 2, 47, 1, '主管按钮权限'),
  (93, 2, 48, 1, '主管按钮权限'),
  (94, 2, 49, 1, '主管按钮权限'),
  (95, 2, 50, 1, '主管按钮权限'),
  (96, 2, 51, 1, '主管按钮权限'),
  (97, 2, 52, 1, '主管按钮权限'),
  (98, 2, 53, 1, '主管按钮权限'),
  (99, 2, 54, 1, '主管按钮权限'),
  (100, 2, 55, 1, '主管按钮权限'),
  (101, 2, 56, 1, '主管按钮权限'),
  (102, 2, 57, 1, '主管按钮权限'),
  (103, 2, 58, 1, '主管按钮权限'),
  (104, 2, 59, 1, '主管按钮权限'),
  (122, 2, 62, 1, '主管按钮权限'),
  (123, 2, 63, 1, '主管按钮权限'),
  (124, 2, 64, 1, '主管按钮权限'),
  (141, 2, 69, 1, '主管按钮权限'),
  (148, 2, 71, 1, '主管按钮权限'),
  (149, 2, 72, 1, '主管按钮权限'),
  (150, 2, 73, 1, '主管按钮权限'),
  (105, 3, 41, 1, '采购入库员按钮权限'),
  (106, 3, 42, 1, '采购入库员按钮权限'),
  (107, 3, 43, 1, '采购入库员按钮权限'),
  (137, 3, 66, 1, '采购入库员按钮权限'),
  (138, 3, 67, 1, '采购入库员按钮权限'),
  (139, 3, 68, 1, '采购入库员按钮权限'),
  (108, 3, 44, 1, '采购入库员按钮权限'),
  (109, 3, 45, 1, '采购入库员按钮权限'),
  (110, 3, 46, 1, '采购入库员按钮权限'),
  (111, 3, 47, 1, '采购入库员按钮权限'),
  (125, 3, 62, 1, '采购入库员按钮权限'),
  (126, 3, 63, 1, '采购入库员按钮权限'),
  (127, 3, 64, 1, '采购入库员按钮权限'),
  (142, 3, 69, 1, '采购入库员按钮权限'),
  (112, 4, 54, 1, '拣货出库员按钮权限'),
  (113, 4, 55, 1, '拣货出库员按钮权限'),
  (114, 4, 56, 1, '拣货出库员按钮权限'),
  (115, 1, 60, 1, '管理员按钮权限');

INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_code`, `status`, `create_by`, `remark`)
VALUES
  (1, '用户状态', 'USER_STATUS', 1, 1, '系统内置字典'),
  (2, '订单状态', 'ORDER_STATUS', 1, 1, '系统内置字典'),
  (3, '库存预警类型', 'STOCK_ALERT_TYPE', 1, 1, '系统内置字典');

INSERT INTO `sys_dict_data` (`id`, `dict_type_code`, `label`, `value`, `sort_no`, `status`, `create_by`, `remark`)
VALUES
  (1, 'USER_STATUS', '启用', '1', 1, 1, 1, '默认用户状态'),
  (2, 'USER_STATUS', '停用', '0', 2, 1, 1, '默认用户状态'),
  (3, 'ORDER_STATUS', '待支付', 'WAIT_PAY', 1, 1, 1, '订单状态'),
  (4, 'ORDER_STATUS', '待分配', 'PENDING', 2, 1, 1, '订单状态'),
  (5, 'ORDER_STATUS', '已分配', 'ALLOCATED', 3, 1, 1, '订单状态'),
  (6, 'ORDER_STATUS', '拣货中', 'PICKING', 4, 1, 1, '订单状态'),
  (7, 'ORDER_STATUS', '待出库', 'WAIT_OUTBOUND', 5, 1, 1, '订单状态'),
  (8, 'ORDER_STATUS', '已完成', 'FINISHED', 6, 1, 1, '订单状态'),
  (9, 'STOCK_ALERT_TYPE', '低库存', 'LOW_STOCK', 1, 1, 1, '库存预警类型'),
  (10, 'STOCK_ALERT_TYPE', '缺货', 'OUT_OF_STOCK', 2, 1, 1, '库存预警类型');

INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `config_name`, `config_type`, `status`, `create_by`, `remark`)
VALUES
  (1, 'dashboard.refresh.interval', '300', '工作台刷新间隔(秒)', 'SYSTEM', 1, 1, '前端轮询参数'),
  (2, 'wave.auto.release.enabled', 'true', '波次自动下发开关', 'BUSINESS', 1, 1, '波次业务参数'),
  (3, 'inventory.warning.threshold.days', '3', '库存预警提前天数', 'WARNING', 1, 1, '预警参数');

INSERT INTO `prod_category` (`id`, `parent_id`, `category_name`, `category_code`, `sort_no`, `status`, `create_by`, `remark`)
VALUES
  (1, 0, '乳制品', 'CAT_DAIRY', 1, 1, 1, '演示分类'),
  (2, 0, '水果', 'CAT_FRUIT', 2, 1, 1, '演示分类'),
  (3, 0, '零食', 'CAT_SNACK', 3, 1, 1, '演示分类');

INSERT INTO `prod_product` (`id`, `sku_code`, `product_name`, `short_name`, `category_id`, `spec`, `unit`, `shelf_life_days`, `purchase_price`, `sale_price`, `safety_stock`, `status`, `create_by`, `remark`)
VALUES
  (1, 'SKU10001', '鲜牛奶 250ml', '鲜牛奶', 1, '250ml/盒', '盒', 7, 4.20, 6.50, 30.000, 1, 1, '演示商品'),
  (2, 'SKU10002', '香蕉 500g', '香蕉', 2, '500g/袋', '袋', 5, 5.20, 8.90, 20.000, 1, 1, '演示商品'),
  (3, 'SKU10003', '原味酸奶 180g', '酸奶', 1, '180g/杯', '杯', 10, 3.80, 5.50, 25.000, 1, 1, '演示商品'),
  (4, 'SKU10004', '薯片 70g', '薯片', 3, '70g/袋', '袋', 180, 2.80, 4.90, 15.000, 1, 1, '演示商品');

INSERT INTO `wh_warehouse` (`id`, `warehouse_code`, `warehouse_name`, `manager_user_id`, `manager_name`, `contact_phone`, `address`, `longitude`, `latitude`, `status`, `create_by`, `remark`)
VALUES
  (1, 'WH001', '闪电仓一号仓', 2, '仓库主管', '13800000001', '深圳市龙岗区闪电仓园区 1 栋', 114.251500, 22.721500, 1, 1, '演示仓库');

INSERT INTO `wh_area` (`id`, `warehouse_id`, `area_code`, `category_id`, `sort_no`, `create_by`, `remark`)
VALUES
  (1, 1, '生鲜区', 1, 1, 1, '乳制品分区'),
  (2, 1, '水果区', 2, 2, 1, '水果分区'),
  (3, 1, '食品区', 3, 3, 1, '零食分区');

INSERT INTO `wh_location` (`id`, `warehouse_id`, `location_code`, `area_id`, `location_type`, `category_id`, `product_id`, `capacity_qty`, `capacity_unit`, `status`, `create_by`, `remark`)
VALUES
  (1, 1, 'SF-01-01', 1, 'PICK', 1, 1, 200.000, '盒', 'IDLE', 1, '鲜牛奶专属库位'),
  (2, 1, 'SF-01-02', 1, 'PICK', 1, 3, 180.000, '杯', 'IDLE', 1, '酸奶专属库位'),
  (3, 1, 'FR-01-01', 2, 'STORAGE', 2, 2, 300.000, '袋', 'IDLE', 1, '香蕉专属库位'),
  (4, 1, 'FD-01-01', 3, 'STORAGE', 3, 4, 80.000, '袋', 'IDLE', 1, '薯片专属库位');

INSERT INTO `inv_stock` (`id`, `warehouse_id`, `location_id`, `product_id`, `qty_on_hand`, `qty_locked`, `qty_available`, `safety_stock`, `last_in_time`, `last_out_time`, `version`, `create_by`, `remark`)
VALUES
  (1, 1, 1, 1, 120.000, 10.000, 110.000, 30.000, NOW(), NOW(), 0, 1, '鲜牛奶库存'),
  (2, 1, 3, 2, 18.000, 4.000, 14.000, 20.000, NOW(), NOW(), 0, 1, '香蕉库存'),
  (3, 1, 2, 3, 96.000, 6.000, 90.000, 25.000, NOW(), NOW(), 0, 1, '酸奶库存'),
  (4, 1, 4, 4, 0.000, 0.000, 0.000, 15.000, NOW(), NOW(), 0, 1, '薯片缺货演示');

INSERT INTO `pur_order` (`id`, `order_no`, `warehouse_id`, `status`, `expected_arrival_date`, `total_amount`, `creator_id`, `reviewer_id`, `submit_time`, `review_time`, `create_by`, `remark`)
VALUES
  (1, 'PO20260320001', 1, 'PENDING_APPROVAL', '2026-03-21', 324.00, 3, 2, NOW(), NULL, 3, '待审核采购单'),
  (2, 'PO20260320002', 1, 'WAIT_ARRIVAL', '2026-03-20', 332.00, 3, 2, NOW(), NOW(), 3, '待到货采购单'),
  (3, 'PO20260320003', 1, 'FINISHED', '2026-03-20', 106.80, 3, 2, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), 3, '已完成入库采购单');

INSERT INTO `pur_order_item` (`id`, `pur_order_id`, `product_id`, `plan_qty`, `received_qty`, `unit_price`, `amount`, `create_by`, `remark`)
VALUES
  (1, 1, 1, 50.000, 0.000, 4.20, 210.00, 3, '待审核采购单明细'),
  (2, 1, 3, 30.000, 0.000, 3.80, 114.00, 3, '待审核采购单明细'),
  (3, 2, 2, 10.000, 0.000, 5.20, 52.00, 3, '待到货采购单明细'),
  (4, 2, 4, 100.000, 0.000, 2.80, 280.00, 3, '待到货采购单明细'),
  (5, 3, 1, 20.000, 20.000, 4.20, 84.00, 3, '已完成采购单明细'),
  (6, 3, 3, 6.000, 6.000, 3.80, 22.80, 3, '已完成采购单明细');

INSERT INTO `pur_inbound_order` (`id`, `inbound_no`, `pur_order_id`, `warehouse_id`, `status`, `inbound_time`, `operator_id`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 'IB20260320001', 3, 1, 'FINISHED', DATE_SUB(NOW(), INTERVAL 4 HOUR), 3, 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), '已完成入库演示单');

INSERT INTO `pur_inbound_order_item` (`id`, `inbound_order_id`, `product_id`, `location_id`, `inbound_qty`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 1, 1, 1, 20.000, 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), '鲜牛奶入库 20 盒'),
  (2, 1, 3, 2, 6.000, 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), '酸奶入库 6 杯');

INSERT INTO `so_order` (`id`, `order_no`, `source_type`, `warehouse_id`, `wave_id`, `receiver_name`, `receiver_phone`, `delivery_address`, `delivery_time_slot`, `priority_level`, `status`, `total_amount`, `total_qty`, `lock_status`, `exception_flag`, `create_by`, `remark`)
VALUES
  (1, 'SO20260320001', 'IMPORT', 1, NULL, '张三', '13900000001', '深圳市龙岗区坂田街道 1 号', '今日 18:00-19:00', 1, 'PENDING', 32.60, 6.000, 0, 0, 2, '待分配订单'),
  (2, 'SO20260320002', 'MANUAL', 1, NULL, '李四', '13900000002', '深圳市南山区科技园 2 号', '今日 19:00-20:00', 2, 'ALLOCATED', 26.00, 4.000, 1, 0, 2, '生鲜区自动波次订单'),
  (3, 'SO20260320003', 'IMPORT', 1, NULL, '王五', '13900000003', '深圳市福田区中心路 3 号', '今日 20:00-21:00', 2, 'WAIT_OUTBOUND', 16.50, 3.000, 1, 0, 2, '生鲜区待出库订单'),
  (4, 'SO20260320004', 'API', 1, NULL, '赵六', '13900000004', '深圳市宝安区创业路 9 号', '今日 21:00-22:00', 3, 'FINISHED', 17.80, 2.000, 0, 0, 2, '水果区已完成订单');

INSERT INTO `so_order_item` (`id`, `so_order_id`, `product_id`, `wave_id`, `order_qty`, `picked_qty`, `shipped_qty`, `unit_price`, `amount`, `create_by`, `remark`)
VALUES
  (1, 1, 1, NULL, 2.000, 0.000, 0.000, 6.50, 13.00, 2, '待自动分波次订单明细'),
  (2, 1, 4, NULL, 4.000, 0.000, 0.000, 4.90, 19.60, 2, '待自动分波次订单明细'),
  (3, 2, 1, 1, 4.000, 0.000, 0.000, 6.50, 26.00, 2, '已分配到生鲜区波次'),
  (4, 3, 3, 2, 3.000, 3.000, 0.000, 5.50, 16.50, 2, '待出库订单明细'),
  (5, 4, 2, 3, 2.000, 2.000, 2.000, 8.90, 17.80, 2, '已完成订单明细');

INSERT INTO `wave_batch` (`id`, `wave_no`, `warehouse_id`, `area_id`, `wave_rule`, `order_count`, `sku_count`, `status`, `window_start`, `window_end`, `generate_mode`, `release_time`, `creator_id`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 'WB2026032018500101', 1, 1, '按10分钟时间窗+分区自动建波次', 1, 1, 'RELEASED', DATE_SUB(NOW(), INTERVAL 40 MINUTE), DATE_SUB(NOW(), INTERVAL 30 MINUTE), 'AUTO', DATE_SUB(NOW(), INTERVAL 30 MINUTE), 2, 2, DATE_SUB(NOW(), INTERVAL 42 MINUTE), DATE_SUB(NOW(), INTERVAL 30 MINUTE), '生鲜区自动波次'),
  (2, 'WB2026032019000101', 1, 1, '按10分钟时间窗+分区自动建波次', 1, 1, 'PICKING', DATE_SUB(NOW(), INTERVAL 60 MINUTE), DATE_SUB(NOW(), INTERVAL 50 MINUTE), 'AUTO', DATE_SUB(NOW(), INTERVAL 50 MINUTE), 2, 2, DATE_SUB(NOW(), INTERVAL 62 MINUTE), DATE_SUB(NOW(), INTERVAL 50 MINUTE), '生鲜区自动波次'),
  (3, 'WB2026032018400102', 1, 2, '按10分钟时间窗+分区自动建波次', 1, 1, 'FINISHED', DATE_SUB(NOW(), INTERVAL 160 MINUTE), DATE_SUB(NOW(), INTERVAL 150 MINUTE), 'AUTO', DATE_SUB(NOW(), INTERVAL 150 MINUTE), 2, 2, DATE_SUB(NOW(), INTERVAL 162 MINUTE), DATE_SUB(NOW(), INTERVAL 90 MINUTE), '水果区自动波次');

INSERT INTO `out_pick_task` (`id`, `task_no`, `wave_id`, `assignee_id`, `status`, `start_time`, `finish_time`, `total_qty`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 'PT20260320001', 1, NULL, 'WAIT_RECEIVE', NULL, NULL, 4.000, 2, DATE_SUB(NOW(), INTERVAL 28 MINUTE), DATE_SUB(NOW(), INTERVAL 28 MINUTE), '待领取拣货任务'),
  (2, 'PT20260320002', 2, 4, 'WAIT_REVIEW', DATE_SUB(NOW(), INTERVAL 40 MINUTE), DATE_SUB(NOW(), INTERVAL 20 MINUTE), 3.000, 2, DATE_SUB(NOW(), INTERVAL 45 MINUTE), DATE_SUB(NOW(), INTERVAL 20 MINUTE), '已完成待复核拣货任务'),
  (3, 'PT20260320003', 3, 4, 'FINISHED', DATE_SUB(NOW(), INTERVAL 140 MINUTE), DATE_SUB(NOW(), INTERVAL 120 MINUTE), 2.000, 2, DATE_SUB(NOW(), INTERVAL 145 MINUTE), DATE_SUB(NOW(), INTERVAL 120 MINUTE), '已完成拣货任务');

INSERT INTO `out_pick_task_item` (`id`, `task_id`, `order_id`, `product_id`, `location_id`, `should_pick_qty`, `actual_pick_qty`, `shortage_qty`, `status`, `create_by`, `remark`)
VALUES
  (1, 1, 2, 1, 1, 4.000, 0.000, 0.000, 'WAIT_PICK', 2, '待领取任务明细'),
  (2, 2, 3, 3, 2, 3.000, 3.000, 0.000, 'PICKED', 2, '待复核任务明细'),
  (3, 3, 4, 2, 3, 2.000, 2.000, 0.000, 'PICKED', 2, '已完成任务明细');

INSERT INTO `out_outbound_order` (`id`, `outbound_no`, `wave_id`, `review_status`, `outbound_status`, `reviewer_id`, `review_time`, `outbound_time`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 'OB20260320001', 2, 'WAIT_REVIEW', 'WAIT_CONFIRM', NULL, NULL, NULL, 2, DATE_SUB(NOW(), INTERVAL 15 MINUTE), DATE_SUB(NOW(), INTERVAL 15 MINUTE), '待复核出库单'),
  (2, 'OB20260320002', 3, 'PASSED', 'FINISHED', 2, DATE_SUB(NOW(), INTERVAL 105 MINUTE), DATE_SUB(NOW(), INTERVAL 90 MINUTE), 2, DATE_SUB(NOW(), INTERVAL 115 MINUTE), DATE_SUB(NOW(), INTERVAL 90 MINUTE), '已完成出库单');

INSERT INTO `out_outbound_order_item` (`id`, `outbound_order_id`, `order_id`, `product_id`, `should_out_qty`, `actual_out_qty`, `create_by`, `remark`)
VALUES
  (1, 1, 3, 3, 3.000, 0.000, 2, '待复核出库明细'),
  (2, 2, 4, 2, 2.000, 2.000, 2, '已完成出库明细');

INSERT INTO `inv_stock_record` (`id`, `record_no`, `warehouse_id`, `location_id`, `product_id`, `biz_type`, `biz_no`, `change_type`, `qty_before`, `qty_change`, `qty_after`, `operator_id`, `operate_time`, `create_by`, `create_time`, `update_time`, `remark`)
VALUES
  (1, 'IR20260320001', 1, 1, 1, 'INBOUND', 'IB20260320001', 'IN', 100.000, 20.000, 120.000, 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), '已完成入库演示流水'),
  (2, 'IR20260320002', 1, 2, 3, 'INBOUND', 'IB20260320001', 'IN', 90.000, 6.000, 96.000, 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), 3, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), '已完成入库演示流水'),
  (3, 'IR20260320003', 1, 3, 2, 'OUTBOUND', 'OB20260320002', 'OUT', 20.000, -2.000, 18.000, 2, DATE_SUB(NOW(), INTERVAL 90 MINUTE), 2, DATE_SUB(NOW(), INTERVAL 90 MINUTE), DATE_SUB(NOW(), INTERVAL 90 MINUTE), '已完成出库演示流水');
