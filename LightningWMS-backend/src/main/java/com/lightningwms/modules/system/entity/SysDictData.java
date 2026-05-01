package com.lightningwms.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_dict_data")
@EqualsAndHashCode(callSuper = true)
public class SysDictData extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("dict_type_code")
    private String dictTypeCode;

    @TableField("label")
    private String label;

    @TableField("value")
    private String value;

    @TableField("sort_no")
    private Integer sortNo;

    @TableField("status")
    private Integer status;
}
