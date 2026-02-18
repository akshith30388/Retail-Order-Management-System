package com.example.retailorder.dto;

import java.util.List;

public class OrderRequestDto {

    private Long customerId;
    private String shippingAddress;
    private String paymentMode;
    private List<OrderItemRequestDto> items;

    public OrderRequestDto() {}

    // ===== GETTERS =====

    public Long getCustomerId() {
        return customerId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public List<OrderItemRequestDto> getItems() {
        return items;
    }

    // ===== SETTERS =====

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public void setItems(List<OrderItemRequestDto> items) {
        this.items = items;
    }
}
