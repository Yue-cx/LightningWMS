package com.lightningwms.modules.customer.vo;

public class CustomerDeliverySlotVO {

    private String value;
    private String label;

    public CustomerDeliverySlotVO() {
    }

    public CustomerDeliverySlotVO(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
