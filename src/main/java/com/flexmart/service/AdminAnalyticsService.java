package com.flexmart.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flexmart.dto.AdminAnalyticsResponse;
import com.flexmart.dto.AdminAnalyticsResponse.DailyOrderCount;
import com.flexmart.dto.AdminAnalyticsResponse.MonthlyRevenue;
import com.flexmart.dto.AdminAnalyticsResponse.TopProduct;
import com.flexmart.entity.Order;
import com.flexmart.entity.OrderItem;
import com.flexmart.repository.OrderRepository;

@Service
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private final OrderRepository orderRepository;

    public AdminAnalyticsService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminAnalyticsResponse getAnalytics() {

        List<Order> orders =
                orderRepository.findAllByOrderByCreatedAtDesc();

        // 1. Orders grouped by status
        Map<String, Long> ordersByStatus = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getOrderStatus,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        // 2. Daily order counts
        Map<LocalDate, Long> dailyMap = orders.stream()
                .filter(order -> order.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().toLocalDate(),
                        TreeMap::new,
                        Collectors.counting()
                ));

        List<DailyOrderCount> dailyOrders =
                dailyMap.entrySet().stream()
                        .map(entry -> new DailyOrderCount(
                                entry.getKey(),
                                entry.getValue()))
                        .toList();

        // 3. Monthly revenue (last 6 months)
        YearMonth currentMonth = YearMonth.now();

        Map<YearMonth, BigDecimal> revenueMap = new TreeMap<>();

        for (int i = 5; i >= 0; i--) {
            revenueMap.put(
                    currentMonth.minusMonths(i),
                    BigDecimal.ZERO
            );
        }

        for (Order order : orders) {

            if (order.getCreatedAt() == null ||
                    order.getTotalAmount() == null ||
                    "CANCELLED".equalsIgnoreCase(
                            order.getOrderStatus())) {
                continue;
            }

            YearMonth month =
                    YearMonth.from(order.getCreatedAt());

            if (revenueMap.containsKey(month)) {
                revenueMap.merge(
                        month,
                        order.getTotalAmount(),
                        BigDecimal::add
                );
            }
        }

        List<MonthlyRevenue> monthlyRevenue =
                revenueMap.entrySet().stream()
                        .map(entry -> new MonthlyRevenue(
                                entry.getKey().toString(),
                                entry.getValue()))
                        .toList();

        // 4. Best-selling products
        Map<String, Long> quantityMap = new LinkedHashMap<>();
        Map<String, BigDecimal> salesMap = new LinkedHashMap<>();

        for (Order order : orders) {

            if ("CANCELLED".equalsIgnoreCase(
                    order.getOrderStatus())) {
                continue;
            }

            for (OrderItem item : order.getItems()) {

                String name = item.getProductName();

                long quantity = item.getQuantity();

                BigDecimal sales = item.getPrice()
                        .multiply(BigDecimal.valueOf(quantity));

                quantityMap.merge(name, quantity, Long::sum);

                salesMap.merge(name, sales, BigDecimal::add);
            }
        }

        // Use a separate list to avoid the effectively-final error
        List<TopProduct> allTopProducts = new ArrayList<>();

        quantityMap.forEach((name, quantity) ->
                allTopProducts.add(
                        new TopProduct(
                                name,
                                quantity,
                                salesMap.get(name)
                        )
                )
        );

        allTopProducts.sort(
                Comparator.comparingLong(
                        TopProduct::getTotalQuantitySold
                ).reversed()
        );

        List<TopProduct> topProducts = allTopProducts.stream()
                .limit(5)
                .toList();

        return new AdminAnalyticsResponse(
                ordersByStatus,
                dailyOrders,
                monthlyRevenue,
                topProducts
        );
    }
}