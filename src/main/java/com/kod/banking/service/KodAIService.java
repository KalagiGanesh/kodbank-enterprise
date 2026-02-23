package com.kod.banking.service;

import com.kod.banking.entity.KodAIMessage;
import com.kod.banking.repository.KodAIRepository;
import com.kod.banking.entity.KodUser;
import com.kod.banking.repository.KodUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KodAIService {

    private static final Logger logger = LoggerFactory.getLogger(KodAIService.class);

    @Autowired
    private KodAIRepository kodAIRepository;

    @Autowired
    private KodUserRepository userRepository;

    @Value("${hf.token:}")
    private String hfToken;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Processes a user's message and returns an AI response
     */
    public Map<String, Object> processMessage(Long userId, String userMessage) {
        try {
            // Validate inputs
            if (userMessage == null || userMessage.trim().isEmpty()) {
                throw new IllegalArgumentException("Message cannot be empty");
            }

            // Get the user to ensure they exist
            KodUser user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Sanitize user input
            String sanitizedMessage = sanitizeInput(userMessage);

            // Save user message to database
            KodAIMessage userMsg = new KodAIMessage(userId, "user", sanitizedMessage);
            kodAIRepository.save(userMsg);

            // Get recent conversation history for context
            List<KodAIMessage> recentMessages = getRecentMessages(userId, 10);
            
            // Prepare the conversation history for the AI
            StringBuilder conversationContext = new StringBuilder();
            conversationContext.append("System: You are KodBank AI Assistant. You provide general banking guidance and support information. You cannot access accounts, perform transactions, or provide real financial advice.\n\n");

            for (KodAIMessage msg : recentMessages) {
                conversationContext.append(msg.getRole()).append(": ").append(msg.getMessage()).append("\n");
            }

            // Add the current user message
            conversationContext.append("user: ").append(sanitizedMessage).append("\n");
            conversationContext.append("assistant:");

            // Call Hugging Face API
            String aiResponse = callHuggingFaceAPI(conversationContext.toString());

            // Save AI response to database
            KodAIMessage aiMsg = new KodAIMessage(userId, "assistant", aiResponse);
            kodAIRepository.save(aiMsg);

            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", aiResponse);
            response.put("timestamp", System.currentTimeMillis());

            logger.info("Successfully processed AI message for user: {}", userId);
            return response;

        } catch (Exception e) {
            logger.error("Error processing AI message for user {}: {}", userId, e.getMessage(), e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "An error occurred while processing your request. Please try again.");
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return errorResponse;
        }
    }

    /**
     * Gets recent messages for a user
     */
    public List<Map<String, Object>> getChatHistory(Long userId) {
        try {
            List<KodAIMessage> messages = getRecentMessages(userId, 50);
            
            return messages.stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error getting chat history for user {}: {}", userId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Clears chat history for a user
     */
    public boolean clearChatHistory(Long userId) {
        try {
            kodAIRepository.deleteByUserId(userId);
            logger.info("Cleared chat history for user: {}", userId);
            return true;
        } catch (Exception e) {
            logger.error("Error clearing chat history for user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Calls the Hugging Face Inference API
     */
    private String callHuggingFaceAPI(String prompt) {
        if (hfToken == null || hfToken.isEmpty()) {
            logger.warn("HF Token not configured. Returning mock response.");
            return "I'm the KodBank AI Assistant. For security reasons, the AI service is not currently available. Please contact support for assistance.";
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(hfToken);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", prompt);
            requestBody.put("parameters", Map.of(
                "max_new_tokens", 200,
                "temperature", 0.7,
                "top_p", 0.9,
                "return_full_text", false
            ));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Using a general text generation model
            String url = "https://api-inference.huggingface.co/models/gpt2";
            String[][] response = restTemplate.postForObject(url, request, String[][].class);

            if (response != null && response.length > 0 && response[0].length > 0) {
                return response[0][0];
            } else {
                logger.warn("Empty response from Hugging Face API");
                return "I'm sorry, I couldn't process your request at the moment. Please try again.";
            }
        } catch (Exception e) {
            logger.error("Error calling Hugging Face API: {}", e.getMessage(), e);
            return "I'm sorry, there was an issue processing your request. Please try again.";
        }
    }

    /**
     * Gets recent messages for a user (limited by count)
     */
    private List<KodAIMessage> getRecentMessages(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return kodAIRepository.findLatestByUserId(userId, pageable)
                .getContent()
                .stream()
                .sorted((m1, m2) -> m1.getTimestamp().compareTo(m2.getTimestamp()))
                .collect(Collectors.toList());
    }

    /**
     * Converts a KodAIMessage to a map representation
     */
    private Map<String, Object> convertToMap(KodAIMessage message) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", message.getId());
        map.put("role", message.getRole());
        map.put("message", message.getMessage());
        map.put("timestamp", message.getTimestamp());
        return map;
    }

    /**
     * Sanitizes user input to prevent injection attacks
     */
    private String sanitizeInput(String input) {
        // Basic sanitization - remove potential harmful characters/sequences
        return input.replaceAll("<script[^>]*>.*?</script>", "")  // Remove script tags
                   .replaceAll("<iframe[^>]*>.*?</iframe>", "")    // Remove iframe tags
                   .replaceAll("javascript:", "")                  // Remove javascript protocol
                   .trim();
    }
}