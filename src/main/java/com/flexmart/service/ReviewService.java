package com.flexmart.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flexmart.dto.ReviewRequest;
import com.flexmart.dto.ReviewResponse;
import com.flexmart.entity.Order;
import com.flexmart.entity.OrderItem;
import com.flexmart.entity.Product;
import com.flexmart.entity.Review;
import com.flexmart.entity.User;
import com.flexmart.repository.OrderRepository;
import com.flexmart.repository.ProductRepository;
import com.flexmart.repository.ReviewRepository;
import com.flexmart.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository) {

        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // Add review
    @Transactional
    public ReviewResponse addReview(
            String email, Long productId, ReviewRequest request) {

        User user = getUser(email);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        boolean purchased = orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .filter(order -> "DELIVERED".equals(order.getOrderStatus()))
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item ->
                        item.getProduct().getId().equals(productId));

        if (!purchased) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can review only delivered products");
        }

        if (reviewRepository.existsByUserIdAndProductId(
                user.getId(), productId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this product");
        }

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setStatus("PENDING");

        return convertToResponse(reviewRepository.save(review));
    }

    // View approved product reviews
    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(Long productId) {

        return reviewRepository
                .findByProductIdAndStatusOrderByCreatedAtDesc(
                        productId, "APPROVED")
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // View my reviews
    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(String email) {

        User user = getUser(email);

        return reviewRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update review
    @Transactional
    public ReviewResponse updateReview(
            String email, Long reviewId, ReviewRequest request) {

        User user = getUser(email);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another customer's review");
        }

        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setStatus("PENDING");
        review.setUpdatedAt(LocalDateTime.now());

        return convertToResponse(reviewRepository.save(review));
    }

    // Delete review
    @Transactional
    public void deleteReview(String email, Long reviewId) {

        User user = getUser(email);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete another customer's review");
        }

        reviewRepository.delete(review);
    }

    // Admin view all reviews
    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviews() {

        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Admin approve/reject review
    @Transactional
    public ReviewResponse updateReviewStatus(
            Long reviewId, String status) {

        if (!"APPROVED".equalsIgnoreCase(status)
                && !"REJECTED".equalsIgnoreCase(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be APPROVED or REJECTED");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        review.setStatus(status.toUpperCase());

        return convertToResponse(reviewRepository.save(review));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private ReviewResponse convertToResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getUser().getName(),
                review.getRating(),
                review.getComment(),
                review.getStatus(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}