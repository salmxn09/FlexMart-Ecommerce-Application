package com.flexmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flexmart.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findAllByOrderByCreatedAtDesc();
}