package com.flexmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Product;
import java.util.*;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    List<Product> findBySellerId(Long sellerId);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByActiveTrue();

    List<Product> findByNameContainingIgnoreCase(String name);
    
    Optional<Product>findByIdAndSellerId(Long productId, Long SellerId);
    
    List<Product> findByActiveTrueAndNameContainingIgnoreCase(String name);

    List<Product> findByActiveTrueAndCategoryId(Long categoryId);
}