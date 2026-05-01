package com.lightningwms.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("inv_stock_record")
@EqualsAndHashCode(callSuper = true)
public class InvStockRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("record_no")
    private String recordNo;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("location_id")
    private Long locationId;

    @TableField("product_id")
    private Long productId;

    @TableField("biz_type")
    private String bizType;

    @TableField("biz_no")
    private String bizNo;

    @TableField("change_type")
    private String changeType;

    @TableField("qty_before")
    private BigDecimal qtyBefore;

    @TableField("qty_change")
    private BigDecimal qtyChange;

    @TableField("qty_after")
    private BigDecimal qtyAfter;

    @TableField("operator_id")
    private Long operatorId;

    @TableField("operate_time")
    private LocalDateTime operateTime;
}
