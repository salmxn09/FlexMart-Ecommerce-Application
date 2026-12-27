package com.flexmart.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.flexmart.dto.ProductRequest;
import com.flexmart.entity.Categories;
import com.flexmart.entity.Product;
import com.flexmart.entity.SellerProfile;
import com.flexmart.repository.CategoryRepository;
import com.flexmart.repository.ProductRepository;
import com.flexmart.repository.SellerProfileRepository;
import com.flexmart.entity.SellerProfile;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final SellerService sellerService;
    
    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            SellerProfileRepository sellerProfileRepository,
            SellerService sellerService) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.sellerProfileRepository = sellerProfileRepository;
        this.sellerService = sellerService;
    }

    // Create Product
    public Product createProduct(ProductRequest request) {

        Categories category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        SellerProfile seller = sellerProfileRepository
                .findById(request.getSellerProfileId())
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        if (!"APPROVED".equals(seller.getStatus())) {
            throw new RuntimeException("Seller is not approved");
        }

        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);
        product.setSeller(seller);
        product.setActive(true);

        return productRepository.save(product);
    }

    // Get All Products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get Product By ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
 // Get products belonging to logged-in seller
    public List<Product> getMyProducts(String email) {

        SellerProfile seller =
                sellerService.getApprovedSellerProfile(email);

        return productRepository.findBySellerId(seller.getId());
    }
}