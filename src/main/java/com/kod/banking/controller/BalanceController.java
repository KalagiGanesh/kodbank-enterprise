package com.kod.banking.controller;

import com.kod.banking.config.JwtUtil;
import com.kod.banking.entity.KodUser;
import com.kod.banking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class BalanceController {

    private static final Logger logger = LoggerFactory.getLogger(BalanceController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // Balance endpoint - requires valid JWT token
    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getUserBalance(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Extract token from Authorization header
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.put("error", "Missing or invalid authorization header");
                logger.warn("Balance request without valid Authorization header");
                return ResponseEntity.status(401).body(response);
            }

            String token = authHeader.substring(7); // Remove "Bearer " prefix
            
            // Validate JWT token
            if (!jwtUtil.validateToken(token)) {
                response.put("error", "Invalid or expired token");
                logger.warn("Balance request with invalid token");
                return ResponseEntity.status(401).body(response);
            }

            // Extract username from token
            String username = jwtUtil.extractUsername(token);
            logger.info("Balance request for user: {}", username);

            // Query user balance from database
            Optional<KodUser> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                response.put("error", "User not found");
                logger.warn("Balance request for non-existent user: {}", username);
                return ResponseEntity.status(404).body(response);
            }

            KodUser user = userOpt.get();
            Double balance = user.getBalance();

            // Return balance
            response.put("balance", balance);
            logger.info("Successfully retrieved balance for user {}: {}", username, balance);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error processing balance request", e);
            response.put("error", "Failed to retrieve balance");
            return ResponseEntity.status(500).body(response);
        }
    }
}