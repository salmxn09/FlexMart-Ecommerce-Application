package com.flexmart.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flexmart.security.JwtService;
import com.flexmart.dto.RegisterRequest;
import com.flexmart.entity.Role;
import com.flexmart.entity.User;
import com.flexmart.repository.RoleRepository;
import com.flexmart.repository.UserRepository;
import com.flexmart.dto.*;
import com.flexmart.repository.NotificationRepository;
import com.flexmart.entity.Notification;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final NotificationRepository notificationRepository;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            NotificationRepository notificationRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.notificationRepository = notificationRepository;
    }

    public String registerCustomer(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        Role customerRole = roleRepository
                .findByRoleName("CUSTOMER")
                .orElseThrow(() ->
                    new RuntimeException("CUSTOMER role not found!"));

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setActive(true);
        user.setRoles(Set.of(customerRole));

        User savedUser = userRepository.save(user);

        // Notify all admins about new customer registration
        notifyAdmins(
                "New Customer Registered",
                "A new customer has registered: "
                        + savedUser.getName()
                        + " (" + savedUser.getEmail() + ")"
        );

        return "Customer registered successfully!";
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

    public AuthResponse loginUser(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                    new RuntimeException("Invalid email or password"));

        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(token, user.getEmail());
    }
}