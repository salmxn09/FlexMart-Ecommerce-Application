package com.flexmart.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.PaymentResponse;
import com.flexmart.dto.UpdatePaymentStatusRequest;
import com.flexmart.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // CUSTOMER: View my payments
    @GetMapping("/payments/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                paymentService.getMyPayments(email));
    }

    // CUSTOMER: View payment details
    @GetMapping("/payments/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponse> getPaymentDetails(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                paymentService.getPaymentDetails(id, email));
    }

    // ADMIN: View all payments
    @GetMapping("/admin/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }

    // ADMIN: Update payment status
    @PutMapping("/admin/payments/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePaymentStatusRequest request) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(
                        id, request.getStatus()));
    }
}