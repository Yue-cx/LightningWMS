package com.lightningwms.modules.wave.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("wave_batch")
@EqualsAndHashCode(callSuper = true)
public class WaveBatch extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("wave_no")
    private String waveNo;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("area_id")
    private Long areaId;

    @TableField("wave_rule")
    private String waveRule;

    @TableField("order_count")
    private Integer orderCount;

    @TableField("sku_count")
    private Integer skuCount;

    @TableField("status")
    private String status;

    @TableField("window_start")
    private LocalDateTime windowStart;

    @TableField("window_end")
    private LocalDateTime windowEnd;

    @TableField("generate_mode")
    private String generateMode;

    @TableField("release_time")
    private LocalDateTime releaseTime;

    @TableField("creator_id")
    private Long creatorId;
}
