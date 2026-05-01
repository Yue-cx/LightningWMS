package com.lightningwms.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("sys_sms_code")
@EqualsAndHashCode(callSuper = true)
public class SysSmsCode extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("biz_type")
    private String bizType;

    @TableField("username")
    private String username;

    @TableField("phone")
    private String phone;

    @TableField("code")
    private String code;

    @TableField("status")
    private String status;

    @TableField("verify_fail_count")
    private Integer verifyFailCount;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("used_time")
    private LocalDateTime usedTime;
}
