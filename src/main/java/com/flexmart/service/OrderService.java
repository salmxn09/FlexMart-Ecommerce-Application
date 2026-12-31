package com.flexmart.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    private final CouponService couponService;
    private final NotificationService notificationService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            AddressRepository addressRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            PaymentService paymentService,
            CouponService couponService,
            NotificationService notificationService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.paymentService = paymentService;
        this.couponService = couponService;
        this.notificationService = notificationService;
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
                    HttpStatus.FORBIDDEN, "Access denied");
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
                        item.getProduct().getSeller().getId()
                ))
                .collect(Collectors.toList());

        Address address = order.getAddress();

        String deliveryAddress =
                address.getAddressLine() + ", "
                + address.getCity() + ", "
                + address.getState() + " - "
                + address.getPincode();

        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getOrderStatus(),
                order.getCreatedAt(),
                address.getId(),
                address.getFullName(),
                deliveryAddress,
                order.getCouponCode(),
                order.getDiscountAmount(),
                items
        );
    }

    // NOTIFY CUSTOMER AND UNIQUE SELLERS
    private void notifyOrderParties(
            Order order, String title, String message, String type) {

        notificationService.createNotification(
                order.getUser(), title, message, type);

        Set<Long> notifiedSellerIds = new HashSet<>();

        for (OrderItem item : order.getItems()) {

            User sellerUser = item.getProduct()
                    .getSeller()
                    .getUser();

            if (notifiedSellerIds.add(sellerUser.getId())) {

                notificationService.createNotification(
                        sellerUser,
                        title,
                        message,
                        type
                );
            }
        }
    }

    // NOTIFY ALL ADMINS
    private void notifyAdminsAboutOrder(Order order) {

        userRepository.findAll().stream()
                .filter(admin -> admin.getRoles().stream()
                        .anyMatch(role ->
                                "ADMIN".equals(role.getRoleName())))
                .forEach(admin ->
                        notificationService.createNotification(
                                admin,
                                "New Order Received",
                                "Order #" + order.getId()
                                        + " has been placed by "
                                        + order.getUser().getName()
                                        + ". Total amount: ₹"
                                        + order.getTotalAmount(),
                                "ADMIN_ALERT"
                        )
                );
    }

    // PLACE ORDER
    @Transactional
    public OrderResponse placeOrder(
            String email, PlaceOrderRequest request) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(request.getAddressId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found"));

            int quantity = cartItem.getQuantity();

            if (!product.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        product.getName() + " is not available");
            }

            if (quantity <= 0 || product.getStock() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal itemSubtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            subtotal = subtotal.add(itemSubtotal);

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

        // APPLY COUPON
        BigDecimal discount = BigDecimal.ZERO;
        String couponCode = request.getCouponCode();

        if (couponCode != null && !couponCode.trim().isEmpty()) {

            couponCode = couponCode.trim().toUpperCase();

            discount = couponService.calculateOrderDiscount(
                    couponCode, subtotal);

            order.setCouponCode(couponCode);
        } else {
            order.setCouponCode(null);
        }

        // FINAL AMOUNT
        BigDecimal finalAmount = subtotal.subtract(discount);

        order.setDiscountAmount(discount);
        order.setTotalAmount(finalAmount);
        order.setOrderStatus("PLACED");

        // SAVE ORDER
        Order savedOrder = orderRepository.save(order);

        // CREATE COD PAYMENT
        paymentService.createCodPayment(savedOrder);

        // INCREASE COUPON USAGE
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            couponService.incrementUsage(couponCode);
        }

        // CLEAR CART
        cartItemRepository.deleteAll(cartItems);

        // NOTIFY CUSTOMER AND SELLERS
        notifyOrderParties(
                savedOrder,
                "New Order Placed",
                "Order #" + savedOrder.getId()
                        + " has been placed successfully.",
                "ORDER_PLACED"
        );

        // NOTIFY ADMINS
        notifyAdminsAboutOrder(savedOrder);

        return convertToResponse(savedOrder);
    }

    // CUSTOMER: MY ORDERS
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = getUser(email);

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // CUSTOMER: ORDER DETAILS
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(Long orderId, String email) {

        User user = getUser(email);

        Order order = getCustomerOrder(orderId, user.getId());

        return convertToResponse(order);
    }

    // CUSTOMER: CANCEL ORDER
    @Transactional
    public OrderResponse cancelOrder(Long orderId, String email) {

        User user = getUser(email);

        Order order = getCustomerOrder(orderId, user.getId());

        if (!order.getOrderStatus().equals("PLACED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only placed orders can be cancelled");
        }

        restoreStock(order);

        order.setOrderStatus("CANCELLED");

        Order savedOrder = orderRepository.save(order);

        notifyOrderParties(
                savedOrder,
                "Order Cancelled",
                "Order #" + savedOrder.getId()
                        + " has been cancelled.",
                "ORDER_CANCELLED"
        );

        return convertToResponse(savedOrder);
    }

    // RESTORE PRODUCT STOCK
    private void restoreStock(Order order) {

        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();

            product.setStock(
                    product.getStock() + item.getQuantity());

            productRepository.save(product);
        }
    }

    // ADMIN: GET ALL ORDERS
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ADMIN: UPDATE ORDER STATUS
    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId, String status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        String newStatus = status.toUpperCase();

        if (!newStatus.equals("CONFIRMED")
                && !newStatus.equals("SHIPPED")
                && !newStatus.equals("DELIVERED")
                && !newStatus.equals("CANCELLED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status");
        }

        if (order.getOrderStatus().equals("CANCELLED")
                || order.getOrderStatus().equals("DELIVERED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order cannot be updated");
        }

        if (newStatus.equals("CANCELLED")) {
            restoreStock(order);
        }

        order.setOrderStatus(newStatus);

        Order savedOrder = orderRepository.save(order);

        notifyOrderParties(
                savedOrder,
                "Order Status Updated",
                "Order #" + savedOrder.getId()
                        + " status is now " + newStatus + ".",
                "ORDER_STATUS"
        );

        return convertToResponse(savedOrder);
    }

    // SELLER: GET MY ORDERS
    @Transactional(readOnly = true)
    public List<OrderResponse> getSellerOrders(String email) {

        User seller = getUser(email);

        return orderRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(order -> order.getItems()
                        .stream()
                        .anyMatch(item -> item.getProduct()
                                .getSeller()
                                .getUser()
                                .getEmail()
                                .equals(email)))
                .map(order -> {

                    List<OrderItemResponse> sellerItems =
                            order.getItems()
                            .stream()
                            .filter(item -> item.getProduct()
                                    .getSeller()
                                    .getUser()
                                    .getEmail()
                                    .equals(email))
                            .map(item -> new OrderItemResponse(
                                    item.getProduct().getId(),
                                    item.getProductName(),
                                    item.getPrice(),
                                    item.getQuantity(),
                                    item.getPrice().multiply(
                                            BigDecimal.valueOf(
                                                    item.getQuantity())),
                                    item.getProduct().getSeller().getId()
                            ))
                            .collect(Collectors.toList());

                    BigDecimal sellerTotal = sellerItems
                            .stream()
                            .map(OrderItemResponse::getSubtotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new OrderResponse(
                            order.getId(),
                            sellerTotal,
                            order.getOrderStatus(),
                            order.getCreatedAt(),
                            order.getAddress().getId(),
                            order.getAddress().getFullName(),
                            order.getAddress().getAddressLine()
                                    + ", "
                                    + order.getAddress().getCity()
                                    + ", "
                                    + order.getAddress().getState()
                                    + " - "
                                    + order.getAddress().getPincode(),
                            sellerItems
                    );
                })
                .collect(Collectors.toList());
    }
}