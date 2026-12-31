package com.flexmart.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.flexmart.entity.User;
import com.flexmart.repository.UserRepository;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader =
                request.getHeader("Authorization");

        System.out.println("\n========== JWT DEBUG ==========");
        System.out.println("REQUEST: " + request.getMethod()
                + " " + request.getRequestURI());
        System.out.println("AUTH HEADER PRESENT: "
                + (authHeader != null
                && authHeader.startsWith("Bearer ")));

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {

            System.out.println("JWT NOT PROVIDED");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            String email = jwtService.extractEmail(token);

            System.out.println("JWT EMAIL EXTRACTED: "
                    + (email != null));

            if (email != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                User user = userRepository.findByEmail(email)
                        .orElse(null);

                if (user != null && user.isActive()
                        && jwtService.isTokenValid(token, email)) {

                    var authorities = user.getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority(
                                    "ROLE_" + role.getRoleName()))
                            .toList();

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    authorities);

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                    System.out.println("JWT EMAIL: " + email);
                    System.out.println("JWT AUTHORITIES: "
                            + authorities);
                    System.out.println(
                            "AUTHENTICATION SET SUCCESSFULLY");

                } else {
                    System.out.println(
                            "USER NOT FOUND, INACTIVE OR INVALID TOKEN");
                }
            }

        } catch (JwtException | IllegalArgumentException ex) {

            System.out.println("JWT ERROR: "
                    + ex.getClass().getSimpleName());

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);

        System.out.println("========== JWT DEBUG END ==========\n");
    }
}