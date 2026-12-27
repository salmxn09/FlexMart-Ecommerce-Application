package com.flexmart.config;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.flexmart.entity.Role;
import com.flexmart.entity.User;
import com.flexmart.repository.RoleRepository;
import com.flexmart.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByEmail(adminEmail)) {
            System.out.println("Admin account already exists.");
            return;
        }

        Role adminRole = roleRepository
                .findByRoleName("ADMIN")
                .orElseThrow(() ->
                    new RuntimeException("ADMIN role not found!"));

        User admin = new User();

        admin.setName(adminName);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setActive(true);
        admin.setRoles(new LinkedHashSet<>(Set.of(adminRole)));

        userRepository.save(admin);

        System.out.println("FlexMart Admin account created!");
    }
}