package com.lightningwms.modules.customer.vo;

import java.math.BigDecimal;

public class CustomerWarehouseVO {

    private Long id;
    private String warehouseCode;
    private String warehouseName;
    private String address;
    private String contactPhone;
    private BigDecimal longitude;
    private BigDecimal latitude;

    public CustomerWarehouseVO() {
    }

    public CustomerWarehouseVO(
        Long id,
        String warehouseCode,
        String warehouseName,
        String address,
        String contactPhone,
        BigDecimal longitude,
        BigDecimal latitude
    ) {
        this.id = id;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.address = address;
        this.contactPhone = contactPhone;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWarehouseCode() {
        return warehouseCode;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }
}
