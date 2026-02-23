package com.kod.banking.controller;

import com.kod.banking.service.KodAIService;
import com.kod.banking.config.JwtUtil;
import com.kod.banking.repository.KodUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/kodai")
public class KodAIController {

    @Autowired
    private KodAIService kodAIService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private KodUserRepository userRepository;

    /**
     * Endpoint to send a message to the AI and get a response
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestHeader("Authorization") String authorizationHeader,
                                                          @RequestBody Map<String, String> request) {
        try {
            // Extract JWT token
            String token = null;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
            }

            if (token == null || !jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
            }

            // Get user ID from token
            String username = jwtUtil.extractUsername(token);
            var user = userRepository.findByUsername(username);
            if (user.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("error", "User not found"));
            }

            Long userId = user.get().getUid();

            // Get the message from the request
            String userMessage = request.get("message");
            if (userMessage == null || userMessage.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Message is required"));
            }

            // Process the message
            Map<String, Object> response = kodAIService.processMessage(userId, userMessage);

            if ((Boolean) response.get("success")) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(500).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }

    /**
     * Endpoint to get chat history for the authenticated user
     */
    @GetMapping("/chat-history")
    public ResponseEntity<?> getChatHistory(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            // Extract JWT token
            String token = null;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
            }

            if (token == null || !jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
            }

            // Get user ID from token
            String username = jwtUtil.extractUsername(token);
            var user = userRepository.findByUsername(username);
            if (user.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("error", "User not found"));
            }

            Long userId = user.get().getUid();

            // Get chat history
            var history = kodAIService.getChatHistory(userId);
            if (history != null) {
                return ResponseEntity.ok(history);
            } else {
                return ResponseEntity.status(500).body(Map.of("error", "Failed to retrieve chat history"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }

    /**
     * Endpoint to clear chat history for the authenticated user
     */
    @DeleteMapping("/clear-chat")
    public ResponseEntity<Map<String, Boolean>> clearChat(@RequestHeader("Authorization") String authorizationHeader) {
        try {
            // Extract JWT token
            String token = null;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
            }

            if (token == null || !jwtUtil.validateToken(token)) {
                return ResponseEntity.status(401).body(Map.of("success", false));
            }

            // Get user ID from token
            String username = jwtUtil.extractUsername(token);
            var user = userRepository.findByUsername(username);
            if (user.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("success", false));
            }

            Long userId = user.get().getUid();

            // Clear chat history
            boolean success = kodAIService.clearChatHistory(userId);
            return ResponseEntity.ok(Map.of("success", success));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false));
        }
    }
}