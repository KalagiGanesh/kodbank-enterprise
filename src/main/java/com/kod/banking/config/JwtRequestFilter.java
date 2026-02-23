package com.kod.banking.config;

import com.kod.banking.service.TokenService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final TokenService tokenService;

    public JwtRequestFilter(JwtUtil jwtUtil, TokenService tokenService) {
        this.jwtUtil = jwtUtil;
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        
        // Skip JWT validation for static resources and public pages
        if (isPublicResource(requestURI)) {
            chain.doFilter(request, response);
            return;
        }
        
        final String requestTokenHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;

        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwtToken);
            } catch (IllegalArgumentException e) {
                System.out.println("Unable to get JWT Token");
            } catch (ExpiredJwtException e) {
                System.out.println("JWT Token has expired");
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            boolean tokenValid = jwtUtil.validateToken(jwtToken) && tokenService.isTokenValid(jwtToken);
            
            if (tokenValid) {
                String role = jwtUtil.extractRole(jwtToken);
                // Ensure role has ROLE_ prefix for Spring Security
                String roleWithPrefix = role != null && role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(username, null,
                                java.util.Collections.singletonList(new SimpleGrantedAuthority(roleWithPrefix)));
                usernamePasswordAuthenticationToken
                        .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            } else {
                // Token is invalid or has been revoked
                System.out.println("Invalid or revoked token: " + jwtToken);
            }
        }
        chain.doFilter(request, response);
    }
    
    private boolean isPublicResource(String requestURI) {
        return requestURI.equals("/") ||
               requestURI.equals("/index.html") ||
               requestURI.equals("/login.html") ||
               requestURI.equals("/register.html") ||
               requestURI.equals("/userdashboard.html") ||
               requestURI.equals("/dashboard.html") ||
               requestURI.equals("/dashboard-kodai.html") ||
               requestURI.startsWith("/css/") ||
               requestURI.startsWith("/js/") ||
               requestURI.startsWith("/images/") ||
               requestURI.startsWith("/api/health");
    }
}