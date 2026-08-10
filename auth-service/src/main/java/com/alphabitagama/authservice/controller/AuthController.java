package com.alphabitagama.authservice.controller;

import com.alphabitagama.authservice.dto.*;
import com.alphabitagama.authservice.service.AuthService;
import com.alphabitagama.common.constant.HeaderConstants;
import com.alphabitagama.common.exception.BaseException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        return new ResponseEntity<>(authService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(@RequestHeader(HeaderConstants.USER_ID) Long userId) {
        return ResponseEntity.ok(authService.getMe(userId));
    }

    @PostMapping("/admin/generate-student-token/{id}")
    public ResponseEntity<TokenResponse> generateStudentToken(
            @PathVariable Long id,
            @RequestHeader(HeaderConstants.USER_ROLE) String role) {
        
        if (!"ROLE_ADMIN".equals(role)) {
            throw new BaseException("Access denied. Admin role required.", HttpStatus.FORBIDDEN);
        }
        
        return ResponseEntity.ok(authService.generateStudentToken(id));
    }
}
