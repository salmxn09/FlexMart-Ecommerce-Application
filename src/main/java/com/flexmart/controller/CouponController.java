package com.flexmart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.*;
import com.flexmart.service.CouponService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    // 1. ADMIN: Create coupon
    @PostMapping("/admin/coupons")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CouponResponse createCoupon(
            @Valid @RequestBody CouponRequest request) {

        return couponService.createCoupon(request);
    }

    // 2. ADMIN: View all coupons
    @GetMapping("/admin/coupons")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CouponResponse> getAllCoupons() {

        return couponService.getAllCoupons();
    }

    // 3. ADMIN: Update coupon
    @PutMapping("/admin/coupons/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CouponResponse updateCoupon(
            @PathVariable Long id,
            @Valid @RequestBody CouponRequest request) {

        return couponService.updateCoupon(id, request);
    }

    // 4. ADMIN: Activate or deactivate coupon
    @PutMapping("/admin/coupons/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public CouponResponse updateCouponStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return couponService.updateCouponStatus(id, active);
    }

    // 5. ADMIN: Delete coupon
    @DeleteMapping("/admin/coupons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCoupon(@PathVariable Long id) {

        couponService.deleteCoupon(id);
    }

    // 6. CUSTOMER: View available coupons
    @GetMapping("/coupons/available")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<CouponResponse> getActiveCoupons() {

        return couponService.getActiveCoupons();
    }

    // 7. CUSTOMER: Apply coupon preview
    @PostMapping("/coupons/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ApplyCouponResponse applyCoupon(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody ApplyCouponRequest request) {

        return couponService.applyCoupon(
                email, request.getCode());
    }
}