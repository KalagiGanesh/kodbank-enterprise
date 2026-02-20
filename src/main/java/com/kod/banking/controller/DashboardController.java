package com.kod.banking.controller;

import com.kod.banking.config.JwtUtil;
import com.kod.banking.dto.UserResponseDto;
import com.kod.banking.service.TokenService;
import com.kod.banking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000"})
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private JwtUtil jwtUtil;
    
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    // Endpoint to get user balance
    @GetMapping("/balance")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getBalance(@RequestHeader("Authorization") String authToken) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Extract token from Authorization header (remove "Bearer " prefix)
            String token = authToken.substring(7);

            // Validate token
            if (!jwtUtil.validateToken(token)) {
                logger.warn("Invalid token received for balance check");
                response.put("error", "Invalid token");
                return ResponseEntity.status(401).body(response);
            }

            // Check if token is valid in database
            if (!tokenService.isTokenValid(token)) {
                logger.warn("Token not found or expired in database: {}", jwtUtil.extractUsername(token));
                response.put("error", "Token not found or expired in database");
                return ResponseEntity.status(401).body(response);
            }

            // Extract username from token
            String username = jwtUtil.extractUsername(token);

            // Get user from database
            Optional<UserResponseDto> userOpt = userService.getUserResponseByUsername(username);
            if (userOpt.isEmpty()) {
                logger.error("User not found: {}", username);
                response.put("error", "User not found");
                return ResponseEntity.status(404).body(response);
            }

            // Return balance
            UserResponseDto user = userOpt.get();
            response.put("balance", user.getBalance());
            response.put("username", user.getUsername());
            response.put("message", "Balance retrieved successfully");
            
            logger.info("Balance retrieved successfully for user: {}", username);

            return ResponseEntity.ok(response);
        } catch (IndexOutOfBoundsException e) {
            logger.error("Invalid authorization header format");
            response.put("error", "Invalid authorization header format");
            return ResponseEntity.status(400).body(response);
        } catch (Exception e) {
            logger.error("Error occurred while retrieving balance", e);
            response.put("error", "An error occurred while retrieving balance: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Alternative endpoint to get balance using cookie
    @GetMapping("/balance-cookie")
    public ResponseEntity<Map<String, Object>> getBalanceFromCookie(
            @CookieValue(value = "jwt_token", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        if (token == null || token.isEmpty()) {
            logger.warn("No token found in cookies for balance check");
            response.put("error", "No token found in cookies");
            return ResponseEntity.status(401).body(response);
        }

        try {
            // Validate token
            if (!jwtUtil.validateToken(token)) {
                logger.warn("Invalid token received from cookie for balance check");
                response.put("error", "Invalid token");
                return ResponseEntity.status(401).body(response);
            }

            // Check if token is valid in database
            if (!tokenService.isTokenValid(token)) {
                logger.warn("Token from cookie not found or expired in database: {}", jwtUtil.extractUsername(token));
                response.put("error", "Token not found or expired in database");
                return ResponseEntity.status(401).body(response);
            }

            // Extract username from token
            String username = jwtUtil.extractUsername(token);

            // Get user from database
            Optional<UserResponseDto> userOpt = userService.getUserResponseByUsername(username);
            if (userOpt.isEmpty()) {
                logger.error("User not found: {}", username);
                response.put("error", "User not found");
                return ResponseEntity.status(404).body(response);
            }

            // Return balance
            UserResponseDto user = userOpt.get();
            response.put("balance", user.getBalance());
            response.put("username", user.getUsername());
            response.put("message", "Balance retrieved successfully");
            
            logger.info("Balance retrieved successfully for user: {}", username);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error occurred while retrieving balance from cookie", e);
            response.put("error", "An error occurred while retrieving balance: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}