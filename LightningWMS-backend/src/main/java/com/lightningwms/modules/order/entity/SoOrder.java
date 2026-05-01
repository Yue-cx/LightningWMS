package com.lightningwms.modules.order.entity;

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
@TableName("so_order")
@EqualsAndHashCode(callSuper = true)
public class SoOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("source_type")
    private String sourceType;

    @TableField("customer_id")
    private Long customerId;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("wave_id")
    private Long waveId;

    @TableField("receiver_name")
    private String receiverName;

    @TableField("receiver_phone")
    private String receiverPhone;

    @TableField("delivery_address")
    private String deliveryAddress;

    @TableField("delivery_time_slot")
    private String deliveryTimeSlot;

    @TableField("delivery_start_time")
    private LocalDateTime deliveryStartTime;

    @TableField("delivered_time")
    private LocalDateTime deliveredTime;

    @TableField("priority_level")
    private Integer priorityLevel;

    @TableField("status")
    private String status;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("total_qty")
    private BigDecimal totalQty;

    @TableField("lock_status")
    private Integer lockStatus;

    @TableField("exception_flag")
    private Integer exceptionFlag;
}
