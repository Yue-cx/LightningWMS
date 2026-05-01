package com.lightningwms.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@TableName("wh_location")
@EqualsAndHashCode(callSuper = true)
public class WhLocation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("warehouse_id")
    private Long warehouseId;

    @TableField("location_code")
    private String locationCode;

    @TableField("area_id")
    private Long areaId;

    @TableField("location_type")
    private String locationType;

    @TableField("category_id")
    private Long categoryId;

    @TableField("product_id")
    private Long productId;

    @TableField("capacity_qty")
    private BigDecimal capacityQty;

    @TableField("capacity_unit")
    private String capacityUnit;

    @TableField("status")
    private String status;
}
