package com.flexmart.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AdminAnalyticsResponse {

    private Map<String, Long> ordersByStatus;
    private List<DailyOrderCount> dailyOrders;
    private List<MonthlyRevenue> monthlyRevenue;
    private List<TopProduct> topProducts;

    public AdminAnalyticsResponse(
            Map<String, Long> ordersByStatus,
            List<DailyOrderCount> dailyOrders,
            List<MonthlyRevenue> monthlyRevenue,
            List<TopProduct> topProducts) {

        this.ordersByStatus = ordersByStatus;
        this.dailyOrders = dailyOrders;
        this.monthlyRevenue = monthlyRevenue;
        this.topProducts = topProducts;
    }

    public Map<String, Long> getOrdersByStatus() {
        return ordersByStatus;
    }

    public List<DailyOrderCount> getDailyOrders() {
        return dailyOrders;
    }

    public List<MonthlyRevenue> getMonthlyRevenue() {
        return monthlyRevenue;
    }

    public List<TopProduct> getTopProducts() {
        return topProducts;
    }

    public static class DailyOrderCount {
        private LocalDate date;
        private long totalOrders;

        public DailyOrderCount(LocalDate date, long totalOrders) {
            this.date = date;
            this.totalOrders = totalOrders;
        }

        public LocalDate getDate() {
            return date;
        }

        public long getTotalOrders() {
            return totalOrders;
        }
    }

    public static class MonthlyRevenue {
        private String month;
        private BigDecimal revenue;

        public MonthlyRevenue(String month, BigDecimal revenue) {
            this.month = month;
            this.revenue = revenue;
        }

        public String getMonth() {
            return month;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }
    }

    public static class TopProduct {
        private String productName;
        private long totalQuantitySold;
        private BigDecimal totalSales;

        public TopProduct(
                String productName,
                long totalQuantitySold,
                BigDecimal totalSales) {

            this.productName = productName;
            this.totalQuantitySold = totalQuantitySold;
            this.totalSales = totalSales;
        }

        public String getProductName() {
            return productName;
        }

        public long getTotalQuantitySold() {
            return totalQuantitySold;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }
    }
}