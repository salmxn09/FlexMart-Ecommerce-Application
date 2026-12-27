package com.flexmart.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.flexmart.entity.SellerProfile;
import com.flexmart.repository.SellerProfileRepository;

@Service
public class SellerAdminService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerAdminService(
            SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public List<SellerProfile> getPendingSellers() {
        return sellerProfileRepository.findAll()
                .stream()
                .filter(seller -> "PENDING".equals(seller.getStatus()))
                .toList();
    }

    public SellerProfile approveSeller(Long id) {
        SellerProfile seller = sellerProfileRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Seller not found"));

        seller.setStatus("APPROVED");

        return sellerProfileRepository.save(seller);
    }

    public SellerProfile rejectSeller(Long id) {
        SellerProfile seller = sellerProfileRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Seller not found"));

        seller.setStatus("REJECTED");

        return sellerProfileRepository.save(seller);
    }
}