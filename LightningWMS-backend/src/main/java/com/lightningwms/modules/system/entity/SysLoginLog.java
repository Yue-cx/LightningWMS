package com.lightningwms.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lightningwms.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_login_log")
public class SysLoginLog extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("action_type")
    private String actionType;

    @TableField("login_status")
    private String loginStatus;

    @TableField("ip")
    private String ip;

    @TableField("browser")
    private String browser;

    @TableField("os")
    private String os;

    @TableField("message")
    private String message;

    @TableField("login_time")
    private LocalDateTime loginTime;
}
