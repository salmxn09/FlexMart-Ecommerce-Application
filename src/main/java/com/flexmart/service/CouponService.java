package com.flexmart.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flexmart.dto.*;
import com.flexmart.entity.*;
import com.flexmart.repository.*;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CouponService(
            CouponRepository couponRepository,
            UserRepository userRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository) {

        this.couponRepository = couponRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    private CouponResponse convert(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinimumOrderAmount(),
                coupon.getMaximumDiscount(),
                coupon.getUsageLimit(),
                coupon.getUsedCount(),
                coupon.getStartDate(),
                coupon.getExpiryDate(),
                coupon.isActive());
    }

    private Coupon getCoupon(String code) {

        return couponRepository.findByCode(
                code.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon not found"));
    }

    private void validateCoupon(Coupon coupon, BigDecimal amount) {

        LocalDateTime now = LocalDateTime.now();

        if (!coupon.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon is inactive");
        }

        if (coupon.getStartDate() != null
                && now.isBefore(coupon.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon is not active yet");
        }

        if (coupon.getExpiryDate() != null
                && now.isAfter(coupon.getExpiryDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon has expired");
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon usage limit reached");
        }

        if (coupon.getMinimumOrderAmount() != null
                && amount.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum order amount not reached");
        }
    }

    private BigDecimal calculateDiscount(
            Coupon coupon, BigDecimal amount) {

        BigDecimal discount;

        if ("PERCENTAGE".equalsIgnoreCase(
                coupon.getDiscountType())) {

            if (coupon.getDiscountValue().compareTo(
                    new BigDecimal("100")) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Percentage discount cannot exceed 100");
            }

            discount = amount.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2,
                            RoundingMode.HALF_UP);

        } else if ("FIXED".equalsIgnoreCase(
                coupon.getDiscountType())) {

            discount = coupon.getDiscountValue();

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid discount type");
        }

        if (coupon.getMaximumDiscount() != null
                && discount.compareTo(
                        coupon.getMaximumDiscount()) > 0) {
            discount = coupon.getMaximumDiscount();
        }

        return discount.min(amount);
    }

    private BigDecimal getCartSubtotal(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cart is empty"));

        List<CartItem> items =
                cartItemRepository.findByCartId(cart.getId());

        if (items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items) {
            total = total.add(
                    item.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(
                                    item.getQuantity())));
        }

        return total;
    }

    // ADMIN: Create coupon
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {

        String code = request.getCode().trim()
                .toUpperCase(Locale.ROOT);

        if (couponRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Coupon already exists");
        }

        String type = request.getDiscountType().toUpperCase();

        if (!type.equals("PERCENTAGE") && !type.equals("FIXED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid discount type");
        }

        if (type.equals("PERCENTAGE")
                && request.getDiscountValue().compareTo(
                        new BigDecimal("100")) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Percentage cannot exceed 100");
        }

        if (request.getUsageLimit() != null
                && request.getUsageLimit() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid usage limit");
        }

        if (request.getMinimumOrderAmount() != null
                && request.getMinimumOrderAmount().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum order amount cannot be negative");
        }

        if (request.getMaximumDiscount() != null
                && request.getMaximumDiscount().signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum discount must be positive");
        }

        if (request.getExpiryDate() != null
                && request.getStartDate() != null
                && request.getExpiryDate().isBefore(
                        request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiry date must be after start date");
        }

        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount());
        coupon.setMaximumDiscount(
                request.getMaximumDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setUsedCount(0);
        coupon.setStartDate(request.getStartDate());
        coupon.setExpiryDate(request.getExpiryDate());
        coupon.setActive(true);

        return convert(couponRepository.save(coupon));
    }

    // ADMIN: Update coupon
    @Transactional
    public CouponResponse updateCoupon(
            Long id, CouponRequest request) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon not found"));

        String code = request.getCode().trim()
                .toUpperCase(Locale.ROOT);

        if (!coupon.getCode().equals(code)
                && couponRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Coupon already exists");
        }

        String type = request.getDiscountType().toUpperCase();

        if (!type.equals("PERCENTAGE") && !type.equals("FIXED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid discount type");
        }

        if (type.equals("PERCENTAGE")
                && request.getDiscountValue().compareTo(
                        new BigDecimal("100")) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Percentage cannot exceed 100");
        }

        if (request.getUsageLimit() != null
                && request.getUsageLimit() < coupon.getUsedCount()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Usage limit cannot be below used count");
        }

        if (request.getExpiryDate() != null
                && request.getStartDate() != null
                && request.getExpiryDate().isBefore(
                        request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiry date must be after start date");
        }

        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount());
        coupon.setMaximumDiscount(
                request.getMaximumDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setStartDate(request.getStartDate());
        coupon.setExpiryDate(request.getExpiryDate());

        return convert(couponRepository.save(coupon));
    }

    // ADMIN: View all coupons
    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {

        return couponRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    // CUSTOMER: View active coupons
    @Transactional(readOnly = true)
    public List<CouponResponse> getActiveCoupons() {

        return couponRepository.findByActiveTrue()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    // ADMIN: Activate or deactivate
    @Transactional
    public CouponResponse updateCouponStatus(
            Long id, boolean active) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon not found"));

        coupon.setActive(active);

        return convert(couponRepository.save(coupon));
    }

    // ADMIN: Delete coupon
    @Transactional
    public void deleteCoupon(Long id) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon not found"));

        couponRepository.delete(coupon);
    }

    // CUSTOMER: Preview coupon
    @Transactional(readOnly = true)
    public ApplyCouponResponse applyCoupon(
            String email, String code) {

        BigDecimal subtotal = getCartSubtotal(email);
        Coupon coupon = getCoupon(code);

        validateCoupon(coupon, subtotal);

        BigDecimal discount =
                calculateDiscount(coupon, subtotal);

        return new ApplyCouponResponse(
                coupon.getCode(),
                subtotal,
                discount,
                subtotal.subtract(discount),
                "Coupon applied successfully");
    }

    // ORDER: Validate and calculate coupon discount
    @Transactional
    public BigDecimal calculateOrderDiscount(
            String code, BigDecimal subtotal) {

        Coupon coupon = getCoupon(code);
        validateCoupon(coupon, subtotal);

        return calculateDiscount(coupon, subtotal);
    }

    // ORDER: Increase coupon usage
    @Transactional
    public void incrementUsage(String code) {

        Coupon coupon = getCoupon(code);
        coupon.setUsedCount(coupon.getUsedCount() + 1);

        couponRepository.save(coupon);
    }
}