package com.lightningwms.modules.customer.vo;

import java.util.List;

public class CustomerCheckoutVO {

    private Long warehouseId;
    private String warehouseName;
    private CustomerCartSummaryVO cart;
    private List<CustomerAddressVO> addressList;
    private String defaultDeliveryTimeSlot;
    private List<CustomerDeliverySlotVO> deliveryTimeSlots;

    public CustomerCheckoutVO() {
    }

    public CustomerCheckoutVO(
        Long warehouseId,
        String warehouseName,
        CustomerCartSummaryVO cart,
        List<CustomerAddressVO> addressList,
        String defaultDeliveryTimeSlot,
        List<CustomerDeliverySlotVO> deliveryTimeSlots
    ) {
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.cart = cart;
        this.addressList = addressList;
        this.defaultDeliveryTimeSlot = defaultDeliveryTimeSlot;
        this.deliveryTimeSlots = deliveryTimeSlots;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public CustomerCartSummaryVO getCart() {
        return cart;
    }

    public void setCart(CustomerCartSummaryVO cart) {
        this.cart = cart;
    }

    public List<CustomerAddressVO> getAddressList() {
        return addressList;
    }

    public void setAddressList(List<CustomerAddressVO> addressList) {
        this.addressList = addressList;
    }

    public String getDefaultDeliveryTimeSlot() {
        return defaultDeliveryTimeSlot;
    }

    public void setDefaultDeliveryTimeSlot(String defaultDeliveryTimeSlot) {
        this.defaultDeliveryTimeSlot = defaultDeliveryTimeSlot;
    }

    public List<CustomerDeliverySlotVO> getDeliveryTimeSlots() {
        return deliveryTimeSlots;
    }

    public void setDeliveryTimeSlots(List<CustomerDeliverySlotVO> deliveryTimeSlots) {
        this.deliveryTimeSlots = deliveryTimeSlots;
    }
}
