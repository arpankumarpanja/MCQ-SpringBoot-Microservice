package com.alphabitagama.common.config;

import com.alphabitagama.common.constant.HeaderConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class InternalApiSecurityFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        if (path.startsWith("/internal/")) {
            String internalSecret = request.getHeader(HeaderConstants.INTERNAL_SECRET_HEADER);
            if (internalSecret == null || !internalSecret.equals(HeaderConstants.INTERNAL_SECRET_VALUE)) {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.getWriter().write("Access Denied: Invalid Internal Secret");
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
