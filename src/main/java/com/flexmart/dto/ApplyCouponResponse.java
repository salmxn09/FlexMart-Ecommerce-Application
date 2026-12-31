package com.flexmart.dto;

import java.math.BigDecimal;

public class ApplyCouponResponse {

    private String couponCode;
    private BigDecimal orderAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String message;

    public ApplyCouponResponse(String couponCode,
            BigDecimal orderAmount,
            BigDecimal discountAmount,
            BigDecimal finalAmount,
            String message) {

        this.couponCode = couponCode;
        this.orderAmount = orderAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.message = message;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public String getMessage() {
        return message;
    }
}