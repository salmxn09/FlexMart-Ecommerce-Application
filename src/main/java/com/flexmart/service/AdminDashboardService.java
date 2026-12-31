package com.flexmart.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flexmart.dto.AdminDashboardResponse;
import com.flexmart.dto.AdminDashboardResponse.RecentOrder;
import com.flexmart.entity.Order;
import com.flexmart.entity.User;
import com.flexmart.repository.OrderRepository;
import com.flexmart.repository.ProductRepository;
import com.flexmart.repository.SellerProfileRepository;
import com.flexmart.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            SellerProfileRepository sellerProfileRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.sellerProfileRepository = sellerProfileRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public AdminDashboardResponse getDashboard() {

        List<User> users = userRepository.findAll();

        long totalCustomers = users.stream()
                .filter(user -> user.getRoles().stream()
                        .anyMatch(role ->
                                "CUSTOMER".equals(role.getRoleName())))
                .count();

        long totalSellers = sellerProfileRepository.count();

        long totalProducts = productRepository.count();

        List<Order> orders =
                orderRepository.findAllByOrderByCreatedAtDesc();

        long totalOrders = orders.size();

        BigDecimal totalRevenue = orders.stream()
                .filter(order ->
                        !"CANCELLED".equalsIgnoreCase(
                                order.getOrderStatus()))
                .map(Order::getTotalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingSellerApprovals =
                sellerProfileRepository.findAll().stream()
                        .filter(seller ->
                                "PENDING".equalsIgnoreCase(
                                        seller.getStatus()))
                        .count();

        List<RecentOrder> recentOrders = orders.stream()
                .limit(5)
                .map(order -> new RecentOrder(
                        order.getId(),
                        order.getUser().getName(),
                        order.getTotalAmount(),
                        order.getOrderStatus(),
                        order.getCreatedAt()))
                .toList();

        return new AdminDashboardResponse(
                totalCustomers,
                totalSellers,
                totalProducts,
                totalOrders,
                totalRevenue,
                pendingSellerApprovals,
                recentOrders
        );
    }
}