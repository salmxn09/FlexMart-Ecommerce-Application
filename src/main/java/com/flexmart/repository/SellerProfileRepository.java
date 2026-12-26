package com.flexmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.SellerProfile;
import java.util.Optional;

public interface SellerProfileRepository
        extends JpaRepository<SellerProfile, Long> {

    Optional<SellerProfile> findByUserId(Long userId);

    boolean existsByStoreName(String storeName);
}