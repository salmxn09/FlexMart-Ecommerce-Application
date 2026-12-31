package com.flexmart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CouponResponse {

    private Long id;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal minimumOrderAmount;
    private BigDecimal maximumDiscount;
    private Integer usageLimit;
    private Integer usedCount;
    private LocalDateTime startDate;
    private LocalDateTime expiryDate;
    private boolean active;

    public CouponResponse(Long id, String code, String discountType,
            BigDecimal discountValue, BigDecimal minimumOrderAmount,
            BigDecimal maximumDiscount, Integer usageLimit,
            Integer usedCount, LocalDateTime startDate,
            LocalDateTime expiryDate, boolean active) {

        this.id = id;
        this.code = code;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minimumOrderAmount = minimumOrderAmount;
        this.maximumDiscount = maximumDiscount;
        this.usageLimit = usageLimit;
        this.usedCount = usedCount;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getDiscountType() { return discountType; }
    public BigDecimal getDiscountValue() { return discountValue; }
    public BigDecimal getMinimumOrderAmount() { return minimumOrderAmount; }
    public BigDecimal getMaximumDiscount() { return maximumDiscount; }
    public Integer getUsageLimit() { return usageLimit; }
    public Integer getUsedCount() { return usedCount; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public boolean isActive() { return active; }
}