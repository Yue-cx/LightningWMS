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
@TableName("pur_inbound_order_item")
@EqualsAndHashCode(callSuper = true)
public class PurInboundOrderItem extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("inbound_order_id")
    private Long inboundOrderId;

    @TableField("product_id")
    private Long productId;

    @TableField("location_id")
    private Long locationId;

    @TableField("inbound_qty")
    private BigDecimal inboundQty;
}
