package com.flexmart.dto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long reviewId;
    private Long productId;
    private String productName;
    private String customerName;
    private Integer rating;
    private String comment;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ReviewResponse(
            Long reviewId,
            Long productId,
            String productName,
            String customerName,
            Integer rating,
            String comment,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.reviewId = reviewId;
        this.productId = productId;
        this.productName = productName;
        this.customerName = customerName;
        this.rating = rating;
        this.comment = comment;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}