package com.flexmart.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flexmart.dto.SellerRequest;
import com.flexmart.entity.Role;
import com.flexmart.entity.User;
import com.flexmart.entity.SellerProfile;
import com.flexmart.repository.UserRepository;
import com.flexmart.repository.RoleRepository;
import com.flexmart.repository.SellerProfileRepository;

@Service
public class SellerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public SellerService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            SellerProfileRepository sellerProfileRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.sellerProfileRepository = sellerProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public SellerProfile registerSeller(SellerRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (sellerProfileRepository.existsByStoreName(request.getStoreName())) {
            throw new RuntimeException("Store name already exists");
        }

        Role sellerRole = roleRepository.findByRoleName("SELLER")
                .orElseThrow(() -> new RuntimeException("SELLER role not found"));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
        user.getRoles().add(sellerRole);

        User savedUser = userRepository.save(user);

        SellerProfile profile = new SellerProfile();
        profile.setUser(savedUser);
        profile.setStoreName(request.getStoreName());
        profile.setDescription(request.getDescription());
        profile.setStatus("PENDING");

        return sellerProfileRepository.save(profile);
    }
 // Get approved seller by logged-in user's email
    public SellerProfile getApprovedSellerProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        SellerProfile seller = sellerProfileRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                    new RuntimeException("Seller profile not found"));

        if (!"APPROVED".equals(seller.getStatus())) {
            throw new RuntimeException("Seller is not approved");
        }

        return seller;
    }
}