package com.lightningwms.modules.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@TableName("so_order_item")
@EqualsAndHashCode(callSuper = true)
public class SoOrderItem extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("so_order_id")
    private Long soOrderId;

    @TableField("product_id")
    private Long productId;

    @TableField("wave_id")
    private Long waveId;

    @TableField("order_qty")
    private BigDecimal orderQty;

    @TableField("picked_qty")
    private BigDecimal pickedQty;

    @TableField("shipped_qty")
    private BigDecimal shippedQty;

    @TableField("unit_price")
    private BigDecimal unitPrice;

    @TableField("amount")
    private BigDecimal amount;
}
