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
@TableName("out_pick_task_item")
@EqualsAndHashCode(callSuper = true)
public class OutPickTaskItem extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("order_id")
    private Long orderId;

    @TableField("product_id")
    private Long productId;

    @TableField("location_id")
    private Long locationId;

    @TableField("should_pick_qty")
    private BigDecimal shouldPickQty;

    @TableField("actual_pick_qty")
    private BigDecimal actualPickQty;

    @TableField("shortage_qty")
    private BigDecimal shortageQty;

    @TableField("status")
    private String status;
}
