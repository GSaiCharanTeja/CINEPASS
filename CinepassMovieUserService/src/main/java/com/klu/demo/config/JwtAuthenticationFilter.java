package com.klu.demo.config;

import com.klu.demo.entity.User;
import com.klu.demo.repository.UserRepository;
import com.klu.demo.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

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

        String authHeader = request.getHeader("Authorization");

        System.out.println("Authorization Header: " + authHeader);

        // No JWT
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            System.out.println("No Bearer token found");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Validate JWT
            if (!jwtService.isTokenValid(token)) {

                System.out.println("JWT is INVALID");

                filterChain.doFilter(request, response);
                return;
            }

            System.out.println("JWT is VALID");

            // Extract email
            String email = jwtService.extractEmail(token);

            System.out.println("Email from JWT: " + email);

            // Find user
            User user = userRepository
                    .findByEmail(email)
                    .orElse(null);

            if (user == null) {

                System.out.println("User not found: " + email);

                filterChain.doFilter(request, response);
                return;
            }

            System.out.println("User found: " + user.getEmail());
            System.out.println("User role: " + user.getRole());

            // Create authentication
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            Collections.singletonList(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + user.getRole()
                                    )
                            )
                    );

            // Store authentication
            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

            System.out.println("Authentication set successfully");

        } catch (Exception e) {

            System.out.println("JWT ERROR: " + e.getMessage());

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}