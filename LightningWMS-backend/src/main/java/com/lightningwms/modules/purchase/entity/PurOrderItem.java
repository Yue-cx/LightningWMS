package com.lightningwms.modules.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@TableName("pur_order_item")
@EqualsAndHashCode(callSuper = true)
public class PurOrderItem extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("pur_order_id")
    private Long purOrderId;

    @TableField("product_id")
    private Long productId;

    @TableField("plan_qty")
    private BigDecimal planQty;

    @TableField("received_qty")
    private BigDecimal receivedQty;

    @TableField("unit_price")
    private BigDecimal unitPrice;

    @TableField("amount")
    private BigDecimal amount;
}
