package com.lightningwms.modules.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@TableName("prod_product")
@EqualsAndHashCode(callSuper = true)
public class ProdProduct extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("sku_code")
    private String skuCode;

    @TableField("product_name")
    private String productName;

    @TableField("short_name")
    private String shortName;

    @TableField("image_url")
    private String imageUrl;

    @TableField("category_id")
    private Long categoryId;

    @TableField("spec")
    private String spec;

    @TableField("unit")
    private String unit;

    @TableField("shelf_life_days")
    private Integer shelfLifeDays;

    @TableField("purchase_price")
    private BigDecimal purchasePrice;

    @TableField("sale_price")
    private BigDecimal salePrice;

    @TableField("safety_stock")
    private BigDecimal safetyStock;

    @TableField("status")
    private Integer status;
}
