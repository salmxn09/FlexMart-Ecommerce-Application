package com.flexmart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flexmart.dto.PaymentResponse;
import com.flexmart.entity.Order;
import com.flexmart.entity.Payment;
import com.flexmart.entity.User;
import com.flexmart.repository.PaymentRepository;
import com.flexmart.repository.UserRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository,
            UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private PaymentResponse convertToResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getAmount(),
                payment.getPaymentDate());
    }

    // CUSTOMER: View my payments
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String email) {

        User user = getUser(email);

        return paymentRepository
                .findByOrderUserIdOrderByIdDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // CUSTOMER: View payment details
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentDetails(
            Long paymentId, String email) {

        User user = getUser(email);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        if (!payment.getOrder().getUser().getId()
                .equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Payment not found");
        }

        return convertToResponse(payment);
    }

    // ADMIN: View all payments
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ADMIN: Update payment status
    @Transactional
    public PaymentResponse updatePaymentStatus(
            Long paymentId, String status) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        String newStatus = status.toUpperCase();

        if (!List.of("PENDING", "PAID").contains(newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment status");
        }

        payment.setPaymentStatus(newStatus);

        if (newStatus.equals("PAID")) {
            payment.setPaymentDate(LocalDateTime.now());
        } else {
            payment.setPaymentDate(null);
        }

        paymentRepository.save(payment);

        return convertToResponse(payment);
    }
 // SYSTEM: Create COD payment after order placement
    @Transactional
    public PaymentResponse createCodPayment(Order order) {

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setPaymentMethod("COD");
        payment.setPaymentStatus("PENDING");
        payment.setAmount(order.getTotalAmount());

        Payment savedPayment = paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }
}