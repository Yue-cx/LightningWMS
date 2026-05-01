package com.lightningwms.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_dict_type")
@EqualsAndHashCode(callSuper = true)
public class SysDictType extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("dict_name")
    private String dictName;

    @TableField("dict_code")
    private String dictCode;

    @TableField("status")
    private Integer status;
}
