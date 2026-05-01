package com.lightningwms.modules.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pur_order")
@EqualsAndHashCode(callSuper = true)
public class PurOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("status")
    private String status;

    @TableField("expected_arrival_date")
    private LocalDate expectedArrivalDate;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("creator_id")
    private Long creatorId;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("review_time")
    private LocalDateTime reviewTime;
}
