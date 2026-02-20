package com.kod.banking.controller;

import com.kod.banking.config.JwtUtil;
import com.kod.banking.dto.LoginRequestDto;
import com.kod.banking.dto.UserRegistrationDto;
import com.kod.banking.dto.UserResponseDto;
import com.kod.banking.entity.KodUser;
import com.kod.banking.service.TokenService;
import com.kod.banking.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000"})
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    // Registration endpoint
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@Valid @RequestBody UserRegistrationDto userDto) {
        Map<String, String> response = new HashMap<>();

        try {
            logger.info("Registration attempt for username: {}", userDto.getUsername());
            
            // Validate if user already exists
            if (userService.existsByUsername(userDto.getUsername())) {
                response.put("error", "Username already exists");
                logger.warn("Registration attempt with existing username: {}", userDto.getUsername());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

            if (userService.existsByEmail(userDto.getEmail())) {
                response.put("error", "Email already exists");
                logger.warn("Registration attempt with existing email: {}", userDto.getEmail());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

            // Create user entity from DTO
            KodUser user = new KodUser();
            user.setUsername(userDto.getUsername());
            user.setEmail(userDto.getEmail());
            user.setPassword(userDto.getPassword());
            user.setPhone(userDto.getPhone());
            user.setRole("customer"); // Default role
            user.setBalance(100000.0); // Default balance

            // Save the user - use safe method that handles constraint violations
            Optional<KodUser> savedUserOpt = userService.saveUserSafely(user);
            
            if (savedUserOpt.isEmpty()) {
                response.put("error", "Username or email already exists");
                logger.warn("Failed to save user due to constraint violation: {}", userDto.getUsername());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
            KodUser savedUser = savedUserOpt.get();

            logger.info("Successfully registered user with ID: {}", savedUser.getUid());
            
            response.put("message", "Registration successful");
            response.put("userId", savedUser.getUid().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error during registration", e);
            response.put("error", "Registration failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@Valid @RequestBody LoginRequestDto loginRequest, HttpServletResponse response) {
        Map<String, String> resp = new HashMap<>();

        try {
            logger.info("Login attempt for username: {}", loginRequest.getUsername());
            
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());

            // Generate JWT token
            String role = userService.findByUsername(loginRequest.getUsername())
                    .map(KodUser::getRole)
                    .orElse("customer");
            
            String token = jwtUtil.generateTokenWithRole(loginRequest.getUsername(), role);

            // Get user ID
            Long userId = userService.findByUsername(loginRequest.getUsername())
                    .map(KodUser::getUid)
                    .orElse(null);

            // Save token in database
            if (userId != null) {
                tokenService.saveToken(token, userId);
            }

            // Create cookie and add to response
            Cookie jwtCookie = new Cookie("jwt_token", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false); // Set to true in production with HTTPS
            jwtCookie.setMaxAge(1 * 60 * 60); // 1 hour (changed from 24 hours for security)
            jwtCookie.setPath("/");
            response.addCookie(jwtCookie);

            logger.info("Successful login for user: {}", loginRequest.getUsername());
            
            resp.put("message", "Login successful");
            resp.put("token", token);
            resp.put("role", role);
            resp.put("username", loginRequest.getUsername());

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            logger.warn("Failed login attempt for username: {} - Error: {}", loginRequest.getUsername(), e.getMessage());
            logger.debug("Login exception details: ", e);
            resp.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resp);
        }
    }

    // Logout endpoint
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletResponse response, @CookieValue(value = "jwt_token", required = false) String token) {
        Map<String, String> resp = new HashMap<>();
        
        if (token != null && !token.isEmpty()) {
            // Delete token from database
            tokenService.deleteToken(token);
            
            // Clear cookie
            Cookie jwtCookie = new Cookie("jwt_token", null);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false); // Set to true in production with HTTPS
            jwtCookie.setMaxAge(0); // Expire the cookie
            jwtCookie.setPath("/");
            response.addCookie(jwtCookie);
            
            logger.info("User logged out successfully");
        }
        
        resp.put("message", "Logged out successfully");
        return ResponseEntity.ok(resp);
    }
}