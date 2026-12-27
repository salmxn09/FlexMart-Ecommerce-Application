package com.flexmart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.AddToCartRequest;
import com.flexmart.dto.UpdateCartItemRequest;
import com.flexmart.dto.CartResponse;
import com.flexmart.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            @AuthenticationPrincipal String email) {

        cartService.addToCart(
                request.getProductId(),
                request.getQuantity(),
                email);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.getCartResponse(email));
    }

    @GetMapping
    public ResponseEntity<CartResponse> getMyCart(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                cartService.getCartResponse(email));
    }

    @PutMapping("/update/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request,
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                cartService.updateCartItem(
                        itemId,
                        request.getQuantity(),
                        email));
    }

    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<CartResponse> removeCartItem(
            @PathVariable Long itemId,
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                cartService.removeCartItem(itemId, email));
    }
    @DeleteMapping("/clear")
    public ResponseEntity<CartResponse> clearCart(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(
                cartService.clearCart(email));
    }
}