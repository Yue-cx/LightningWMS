package com.lightningwms.modules.warehouse.vo;

public class WarehouseManagerOptionVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;

    public WarehouseManagerOptionVO() {
    }

    public WarehouseManagerOptionVO(Long id, String username, String realName, String phone) {
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
