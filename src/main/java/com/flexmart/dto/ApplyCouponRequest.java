package com.flexmart.dto;

import jakarta.validation.constraints.NotBlank;

public class ApplyCouponRequest {

    @NotBlank
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}