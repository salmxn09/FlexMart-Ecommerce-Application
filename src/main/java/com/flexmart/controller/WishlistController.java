package com.flexmart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.WishlistResponse;
import com.flexmart.service.WishlistService;

@RestController
@RequestMapping("/api/wishlist")
@PreAuthorize("hasRole('CUSTOMER')")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    // Add product to wishlist
    @PostMapping("/add/{productId}")
    public ResponseEntity<WishlistResponse> addToWishlist(
            @PathVariable Long productId,
            @AuthenticationPrincipal String email) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistService.addToWishlist(email, productId));
    }

    // View my wishlist
    @GetMapping
    public ResponseEntity<List<WishlistResponse>> getMyWishlist(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(wishlistService.getMyWishlist(email));
    }

    // Remove product from wishlist
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long productId,
            @AuthenticationPrincipal String email) {

        wishlistService.removeFromWishlist(email, productId);
        return ResponseEntity.noContent().build();
    }

    // Clear wishlist
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearWishlist(
            @AuthenticationPrincipal String email) {

        wishlistService.clearWishlist(email);
        return ResponseEntity.noContent().build();
    }
}