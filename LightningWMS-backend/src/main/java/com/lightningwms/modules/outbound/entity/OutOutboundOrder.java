package com.lightningwms.modules.outbound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("out_outbound_order")
@EqualsAndHashCode(callSuper = true)
public class OutOutboundOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("outbound_no")
    private String outboundNo;

    @TableField("wave_id")
    private Long waveId;

    @TableField("review_status")
    private String reviewStatus;

    @TableField("outbound_status")
    private String outboundStatus;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("review_time")
    private LocalDateTime reviewTime;

    @TableField("outbound_time")
    private LocalDateTime outboundTime;
}
