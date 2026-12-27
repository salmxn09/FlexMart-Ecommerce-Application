package com.flexmart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.SellerRequest;
import com.flexmart.entity.SellerProfile;
import com.flexmart.service.SellerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @PostMapping("/register")
    public ResponseEntity<SellerProfile> registerSeller(
            @Valid @RequestBody SellerRequest request) {

        SellerProfile profile = sellerService.registerSeller(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(profile);
    }
}