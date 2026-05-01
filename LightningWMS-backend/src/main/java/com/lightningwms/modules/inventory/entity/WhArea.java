package com.lightningwms.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("wh_area")
@EqualsAndHashCode(callSuper = true)
public class WhArea extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("area_code")
    private String areaCode;

    @TableField("category_id")
    private Long categoryId;

    @TableField("sort_no")
    private Integer sortNo;
}
