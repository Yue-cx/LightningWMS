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
@TableName("inv_stock")
@EqualsAndHashCode(callSuper = true)
public class InvStock extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("location_id")
    private Long locationId;

    @TableField("product_id")
    private Long productId;

    @TableField("qty_on_hand")
    private BigDecimal qtyOnHand;

    @TableField("qty_locked")
    private BigDecimal qtyLocked;

    @TableField("qty_available")
    private BigDecimal qtyAvailable;

    @TableField("safety_stock")
    private BigDecimal safetyStock;

    @TableField("last_in_time")
    private LocalDateTime lastInTime;

    @TableField("last_out_time")
    private LocalDateTime lastOutTime;

    @TableField("version")
    private Integer version;
}

