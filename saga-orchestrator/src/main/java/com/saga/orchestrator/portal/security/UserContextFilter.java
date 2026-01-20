package com.saga.orchestrator.portal.security;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
public class UserContextFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID = "correlation-id";
    public static final String USER_ID = "user-id";
    public static final String AUTH_TOKEN = "auth-token";

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, 
                                   HttpServletResponse httpServletResponse, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        // Extract user ID from header or session (in a real app, this would be from JWT or session)
        String userId = httpServletRequest.getHeader(USER_ID);
        if (userId == null || userId.isEmpty()) {
            // For demo purposes, we'll use a default user
            userId = "demo-user";
        }
        
        // Store the user ID in the request attributes for later use
        httpServletRequest.setAttribute(USER_ID, userId);
        
        // Add correlation ID if not present
        String correlationId = httpServletRequest.getHeader(CORRELATION_ID);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        httpServletResponse.addHeader(CORRELATION_ID, correlationId);
        
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }
}