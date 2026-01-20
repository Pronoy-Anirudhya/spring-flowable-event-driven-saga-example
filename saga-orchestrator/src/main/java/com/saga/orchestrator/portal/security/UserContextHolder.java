package com.saga.orchestrator.portal.security;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

public class UserContextHolder {
    
    public static String getCurrentUserId() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            Object userId = requestAttributes.getAttribute(UserContextFilter.USER_ID, RequestAttributes.SCOPE_REQUEST);
            if (userId != null) {
                return userId.toString();
            }
        }
        // Default fallback for demo purposes
        return "demo-user";
    }
}