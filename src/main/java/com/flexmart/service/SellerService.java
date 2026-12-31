package com.flexmart.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flexmart.dto.SellerRequest;
import com.flexmart.entity.Role;
import com.flexmart.entity.User;
import com.flexmart.entity.SellerProfile;
import com.flexmart.entity.Notification;
import com.flexmart.repository.UserRepository;
import com.flexmart.repository.RoleRepository;
import com.flexmart.repository.SellerProfileRepository;
import com.flexmart.repository.NotificationRepository;

@Service
public class SellerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationRepository notificationRepository;

    public SellerService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            SellerProfileRepository sellerProfileRepository,
            PasswordEncoder passwordEncoder,
            NotificationRepository notificationRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.sellerProfileRepository = sellerProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationRepository = notificationRepository;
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

        SellerProfile savedProfile = sellerProfileRepository.save(profile);

        // Notify all admins about new seller registration
        notifyAdmins(
                "New Seller Registration",
                "A new seller has registered: "
                        + savedUser.getName()
                        + " | Store: " + savedProfile.getStoreName()
                        + " | Status: PENDING"
        );

        return savedProfile;
    }

    private void notifyAdmins(String title, String message) {

        userRepository.findAll().stream()
                .filter(admin -> admin.getRoles().stream()
                        .anyMatch(role ->
                                "ADMIN".equals(role.getRoleName())))
                .forEach(admin -> {

                    Notification notification = new Notification();
                    notification.setUser(admin);
                    notification.setTitle(title);
                    notification.setMessage(message);
                    notification.setType("ADMIN_ALERT");

                    notificationRepository.save(notification);
                });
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