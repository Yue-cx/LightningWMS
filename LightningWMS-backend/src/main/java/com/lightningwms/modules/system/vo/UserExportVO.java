package com.lightningwms.modules.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserExportVO {

    private String username;
    private String realName;
    private String roleName;
    private String statusText;
    private String phone;
    private String email;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
    private String remark;
}
