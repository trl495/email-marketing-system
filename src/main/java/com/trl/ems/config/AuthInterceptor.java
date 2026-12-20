package com.trl.ems.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) 
            throws Exception {
        
        HttpSession session = request.getSession(false);
        
        // Check if user is logged in
        if (session != null && session.getAttribute("loggedInUser") != null) {
            return true;  // Allow access
        }
        
        // Not logged in - redirect to login page
        response.sendRedirect("/login");
        return false;
    }
}