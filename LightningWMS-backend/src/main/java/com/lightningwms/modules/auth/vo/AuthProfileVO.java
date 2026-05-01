package com.lightningwms.modules.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthProfileVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Integer status;
    private String statusText;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
    private List<String> roles;
    private List<String> roleNames;
    private List<String> permissions;
}
