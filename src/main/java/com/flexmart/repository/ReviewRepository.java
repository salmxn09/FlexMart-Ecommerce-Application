package com.flexmart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flexmart.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(
            Long productId, String status);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Review> findByUserIdAndProductId(
            Long userId, Long productId);

    boolean existsByUserIdAndProductId(
            Long userId, Long productId);

    List<Review> findAllByOrderByCreatedAtDesc();
}