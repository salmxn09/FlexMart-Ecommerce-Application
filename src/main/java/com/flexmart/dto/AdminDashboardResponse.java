package com.flexmart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AdminDashboardResponse {

    private long totalCustomers;
    private long totalSellers;
    private long totalProducts;
    private long totalOrders;
    private BigDecimal totalRevenue;
    private long pendingSellerApprovals;
    private List<RecentOrder> recentOrders;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(
            long totalCustomers,
            long totalSellers,
            long totalProducts,
            long totalOrders,
            BigDecimal totalRevenue,
            long pendingSellerApprovals,
            List<RecentOrder> recentOrders) {

        this.totalCustomers = totalCustomers;
        this.totalSellers = totalSellers;
        this.totalProducts = totalProducts;
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.pendingSellerApprovals = pendingSellerApprovals;
        this.recentOrders = recentOrders;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalSellers() {
        return totalSellers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public long getPendingSellerApprovals() {
        return pendingSellerApprovals;
    }

    public List<RecentOrder> getRecentOrders() {
        return recentOrders;
    }

    public static class RecentOrder {

        private Long orderId;
        private String customerName;
        private BigDecimal totalAmount;
        private String orderStatus;
        private LocalDateTime createdAt;

        public RecentOrder() {
        }

        public RecentOrder(
                Long orderId,
                String customerName,
                BigDecimal totalAmount,
                String orderStatus,
                LocalDateTime createdAt) {

            this.orderId = orderId;
            this.customerName = customerName;
            this.totalAmount = totalAmount;
            this.orderStatus = orderStatus;
            this.createdAt = createdAt;
        }

        public Long getOrderId() {
            return orderId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}