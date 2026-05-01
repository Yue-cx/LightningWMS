package com.lightningwms.modules.warehouse.vo;

public class WarehouseOptionVO {

    private Long id;
    private String warehouseCode;
    private String warehouseName;

    public WarehouseOptionVO() {
    }

    public WarehouseOptionVO(Long id, String warehouseCode, String warehouseName) {
        this.id = id;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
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
}
