# 闪电仓业务管理系统数据库建表 SQL 初稿说明

## 1. 文档说明

本文档用于说明“闪电仓业务管理系统”一期数据库建表 SQL 初稿的组成、执行方式和使用建议。对应的实际建表脚本文件为：

- `D:\code\LightningWMS\数据库建表SQL初稿.sql`

该脚本基于前期数据库设计文档整理而成，目标是提供一套可以直接初始化数据库结构的 MySQL 建表方案。

## 2. 脚本适用范围

本 SQL 初稿面向系统一期开发，覆盖以下业务模块：

- 系统权限模块
- 商品与供应商模块
- 仓库与库位模块
- 库存管理模块
- 采购与入库模块
- 销售订单模块
- 波次管理模块
- 拣货与出库模块

## 3. 脚本设计原则

- 基于 `MySQL 8.0`
- 字符集统一使用 `utf8mb4`
- 存储引擎统一使用 `InnoDB`
- 统一使用 `bigint` 作为主键
- 统一包含审计字段和逻辑删除字段
- 使用索引而非强外键约束，方便开发、测试和批量导入

## 4. 脚本内容组成

该脚本主要分为以下部分：

### 4.1 数据库初始化

- 创建数据库 `lightning_wms`
- 指定字符集和排序规则

### 4.2 系统权限表

- `sys_user`
- `sys_role`
- `sys_menu`
- `sys_user_role`
- `sys_role_menu`
- `sys_dict_type`
- `sys_dict_data`
- `sys_config`
- `sys_oper_log`
- `sys_login_log`

### 4.3 商品与仓储基础表

- `prod_category`
- `prod_supplier`
- `prod_product`
- `wh_warehouse`
- `wh_location`

### 4.4 库存表

- `inv_stock`
- `inv_stock_record`
- `inv_adjust_order`
- `inv_adjust_order_item`
- `inv_alert_record`

### 4.5 采购入库表

- `pur_order`
- `pur_order_item`
- `pur_inbound_order`
- `pur_inbound_order_item`

### 4.6 订单与出库表

- `so_order`
- `so_order_item`
- `so_order_exception`
- `wave_batch`
- `wave_order_rel`
- `out_pick_task`
- `out_pick_task_item`
- `out_outbound_order`
- `out_outbound_order_item`

## 5. 执行建议

建议按以下步骤执行：

1. 在本地或测试环境准备 MySQL 8.0 数据库。
2. 使用数据库客户端连接目标实例。
3. 执行 `数据库建表SQL初稿.sql`。
4. 检查所有表、索引和注释是否创建成功。
5. 再根据开发需要补充初始化角色、管理员账号和字典数据。

## 6. 使用注意事项

- 本脚本为一期建表初稿，后续开发中仍可能根据实际代码实现进行字段微调。
- 当前脚本未强制建立外键约束，而是采用业务层控制数据一致性。
- 若后续需要生产环境使用，应进一步补充初始化数据脚本、备份脚本和迁移脚本。
- 若需要支持多仓、多组织或更多角色权限，可在现有模型上继续扩展。

## 7. 后续建议

- 在完成建表后补充初始化数据脚本。
- 在后端开发阶段同步编写 MyBatis-Plus 实体类和 Mapper。
- 在接口联调阶段根据实际返回字段微调表字段命名。
- 在论文中可将该脚本作为数据库设计的实现依据，并配合 E-R 图进行说明。

## 8. 总结

本 SQL 初稿说明文档与对应的 `.sql` 文件共同构成了一期数据库落地方案。说明文档用于解释脚本用途和执行方式，SQL 文件用于真正初始化数据表结构。两者配合使用，可以直接支撑后续项目建库和后端开发工作。
