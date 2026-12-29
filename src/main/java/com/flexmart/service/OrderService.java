package com.flexmart.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flexmart.dto.*;
import com.flexmart.entity.*;
import com.flexmart.repository.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PaymentService paymentService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            AddressRepository addressRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            PaymentService paymentService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.paymentService = paymentService;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private Order getCustomerOrder(Long orderId, Long userId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found");
        }

        return order;
    }

    private OrderResponse convertToResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())),
                        item.getProduct().getSeller().getId()))
                .collect(Collectors.toList());

        Address address = order.getAddress();

        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getOrderStatus(),
                order.getCreatedAt(),
                address.getId(),
                address.getFullName(),
                address.getAddressLine() + ", "
                        + address.getCity() + ", "
                        + address.getState() + " - "
                        + address.getPincode(),
                items);
    }

    // CUSTOMER: Place order and automatically create COD payment
    @Transactional
    public OrderResponse placeOrder(
            String email, PlaceOrderRequest request) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(request.getAddressId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Address not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cart is empty"));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found"));

            int quantity = cartItem.getQuantity();

            if (!product.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        product.getName() + " is unavailable");
            }

            if (quantity <= 0 || product.getStock() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            total = total.add(subtotal);

            product.setStock(product.getStock() - quantity);
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(quantity);

            order.getItems().add(orderItem);
        }

        order.setTotalAmount(total);
        order.setOrderStatus("PLACED");

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Automatically create COD payment
        paymentService.createCodPayment(savedOrder);

        // Clear customer cart
        cartItemRepository.deleteAll(cartItems);

        return convertToResponse(savedOrder);
    }

    // CUSTOMER: View my orders
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = getUser(email);

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // CUSTOMER: View order details
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(Long orderId, String email) {

        User user = getUser(email);
        Order order = getCustomerOrder(orderId, user.getId());

        return convertToResponse(order);
    }

    // CUSTOMER: Cancel order
    @Transactional
    public void cancelOrder(Long orderId, String email) {

        User user = getUser(email);
        Order order = getCustomerOrder(orderId, user.getId());

        if (!order.getOrderStatus().equals("PLACED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only placed orders can be cancelled");
        }

        restoreStock(order);

        order.setOrderStatus("CANCELLED");
        orderRepository.save(order);
    }

    // Restore product stock
    private void restoreStock(Order order) {

        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            product.setStock(
                    product.getStock() + item.getQuantity());

            productRepository.save(product);
        }
    }

    // ADMIN: View all orders
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ADMIN: Update order status
    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId, String status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        String newStatus = status.toUpperCase();

        if (!List.of("CONFIRMED", "SHIPPED",
                "DELIVERED", "CANCELLED").contains(newStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid order status");
        }

        if (order.getOrderStatus().equals("CANCELLED")
                || order.getOrderStatus().equals("DELIVERED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This order cannot be updated");
        }

        if (newStatus.equals("CANCELLED")) {
            restoreStock(order);
        }

        order.setOrderStatus(newStatus);
        orderRepository.save(order);

        return convertToResponse(order);
    }

    // SELLER: View seller-specific orders
    @Transactional(readOnly = true)
    public List<OrderResponse> getSellerOrders(String email) {

        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(order -> order.getItems().stream()
                        .anyMatch(item -> item.getProduct()
                                .getSeller().getUser().getEmail()
                                .equals(email)))
                .map(order -> {

                    List<OrderItem> sellerItems = order.getItems()
                            .stream()
                            .filter(item -> item.getProduct()
                                    .getSeller().getUser().getEmail()
                                    .equals(email))
                            .collect(Collectors.toList());

                    BigDecimal sellerTotal = sellerItems.stream()
                            .map(item -> item.getPrice()
                                    .multiply(BigDecimal.valueOf(
                                            item.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new OrderResponse(
                            order.getId(),
                            sellerTotal,
                            order.getOrderStatus(),
                            order.getCreatedAt(),
                            order.getAddress().getId(),
                            order.getAddress().getFullName(),
                            order.getAddress().getAddressLine() + ", "
                                    + order.getAddress().getCity() + ", "
                                    + order.getAddress().getState() + " - "
                                    + order.getAddress().getPincode(),
                            sellerItems.stream()
                                    .map(item -> new OrderItemResponse(
                                            item.getProduct().getId(),
                                            item.getProductName(),
                                            item.getPrice(),
                                            item.getQuantity(),
                                            item.getPrice().multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity())),
                                            item.getProduct().getSeller()
                                                    .getId()))
                                    .collect(Collectors.toList()));
                })
                .collect(Collectors.toList());
    }
}