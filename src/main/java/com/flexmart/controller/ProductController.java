package com.flexmart.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.ProductRequest;
import com.flexmart.entity.Product;
import com.flexmart.service.ProductService;
import com.flexmart.dto.SellerProductRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Create Product - ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = productService.createProduct(request);

        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    // Get All Products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {

        return ResponseEntity.ok(productService.getAllProducts());
    }
    @GetMapping("/my")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<List<Product>> getMyProducts(
            @AuthenticationPrincipal String email) {

        return ResponseEntity.ok(productService.getMyProducts(email));
    }
    @PostMapping("/my")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Product> createSellerProduct(
            @Valid @RequestBody SellerProductRequest request,
            @AuthenticationPrincipal String email) {

        Product product = productService.createSellerProduct(request, email);

        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }
    @PutMapping("/my/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Product> updateSellerProduct(
            @PathVariable Long id,
            @Valid @RequestBody SellerProductRequest request,
            @AuthenticationPrincipal String email) {

        Product updatedProduct =
                productService.updateSellerProduct(id, request, email);

        return ResponseEntity.ok(updatedProduct);
    }
    //Delete
    @DeleteMapping("/my/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<String> deleteSellerProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {

        productService.deleteSellerProduct(id, email);

        return ResponseEntity.ok("Product deleted successfully");
    }
 // Get all active products for customers
    @GetMapping("/active")
    public ResponseEntity<List<Product>> getActiveProducts() {
        return ResponseEntity.ok(productService.getActiveProducts());
    }

    // Search active products by name
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(
            @RequestParam String name) {
        return ResponseEntity.ok(productService.searchProducts(name));
    }

    // Get active products by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>> getProductsByCategory(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(
                productService.getProductsByCategory(categoryId));
    }
    // Get Product By ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {

        return ResponseEntity.ok(productService.getProductById(id));
    }
}