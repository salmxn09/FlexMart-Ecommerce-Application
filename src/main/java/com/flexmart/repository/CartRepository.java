package com.flexmart.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserId(Long userId);
}