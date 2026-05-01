package com.lightningwms.modules.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserListVO {

    private Long id;
    private String username;
    private String realName;
    private String roleName;
    private Integer status;
    private String statusText;
    private String phone;
    private String email;
    private String avatar;
}
