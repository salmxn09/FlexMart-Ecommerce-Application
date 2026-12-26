package com.flexmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.SellerOrder;

public interface SellerOrderRepository
        extends JpaRepository<SellerOrder, Long> {

    List<SellerOrder> findBySellerId(Long sellerId);
    List<SellerOrder> findByOrderId(Long orderId);
}