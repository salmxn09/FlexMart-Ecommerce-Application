package com.flexmart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long orderId;
    private BigDecimal totalAmount;
    private String orderStatus;
    private LocalDateTime createdAt;
    private Long addressId;
    private String deliveryName;
    private String deliveryAddress;
    private List<OrderItemResponse> items;

    public OrderResponse(Long orderId, BigDecimal totalAmount,
            String orderStatus, LocalDateTime createdAt,
            Long addressId, String deliveryName,
            String deliveryAddress, List<OrderItemResponse> items) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.createdAt = createdAt;
        this.addressId = addressId;
        this.deliveryName = deliveryName;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
    }

    public Long getOrderId() { return orderId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getOrderStatus() { return orderStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getAddressId() { return addressId; }
    public String getDeliveryName() { return deliveryName; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public List<OrderItemResponse> getItems() { return items; }
}