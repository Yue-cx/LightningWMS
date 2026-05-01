package com.lightningwms.modules.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("pur_inbound_order")
@EqualsAndHashCode(callSuper = true)
public class PurInboundOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("inbound_no")
    private String inboundNo;

    @TableField("pur_order_id")
    private Long purOrderId;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("status")
    private String status;

    @TableField("inbound_time")
    private LocalDateTime inboundTime;

    @TableField("operator_id")
    private Long operatorId;
}
