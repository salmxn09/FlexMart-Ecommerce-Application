package com.flexmart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.ReviewRequest;
import com.flexmart.dto.ReviewResponse;
import com.flexmart.dto.UpdateReviewStatusRequest;
import com.flexmart.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Add review
    @PostMapping("/reviews/add/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable Long productId,
            @AuthenticationPrincipal String email,
            @Valid @RequestBody ReviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(email, productId, request));
    }

    // View product reviews
    @GetMapping("/reviews/product/{productId}")
    public ResponseEntity<List<ReviewResponse>> getProductReviews(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getProductReviews(productId));
    }

    // View my reviews
    @GetMapping("/reviews/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ReviewResponse>> getMyReviews(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(reviewService.getMyReviews(email));
    }

    // Update review
    @PutMapping("/reviews/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long id,
            @AuthenticationPrincipal String email,
            @Valid @RequestBody ReviewRequest request) {

        return ResponseEntity.ok(
                reviewService.updateReview(email, id, request));
    }

    // Delete review
    @DeleteMapping("/reviews/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {

        reviewService.deleteReview(email, id);
        return ResponseEntity.noContent().build();
    }

    // Admin view all reviews
    @GetMapping("/admin/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReviewResponse>> getAllReviews() {

        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    // Admin approve/reject review
    @PutMapping("/admin/reviews/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReviewResponse> updateReviewStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewStatusRequest request) {

        return ResponseEntity.ok(
                reviewService.updateReviewStatus(id, request.getStatus()));
    }
}