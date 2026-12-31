package com.flexmart.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateReviewStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}