package com.lightningwms.modules.outbound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@TableName("out_outbound_order_item")
@EqualsAndHashCode(callSuper = true)
public class OutOutboundOrderItem extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("outbound_order_id")
    private Long outboundOrderId;

    @TableField("order_id")
    private Long orderId;

    @TableField("product_id")
    private Long productId;

    @TableField("should_out_qty")
    private BigDecimal shouldOutQty;

    @TableField("actual_out_qty")
    private BigDecimal actualOutQty;
}
