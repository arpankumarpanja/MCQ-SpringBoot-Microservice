package com.alphabitagama.authservice.service;

import com.alphabitagama.authservice.dto.*;
import com.alphabitagama.authservice.entity.User;
import com.alphabitagama.authservice.repository.UserRepository;
import com.alphabitagama.authservice.util.JwtUtil;
import com.alphabitagama.common.exception.BaseException;
import com.alphabitagama.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BaseException("Email already exists", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setGuardianName(request.getGuardianName());
        user.setGuardianPhone(request.getGuardianPhone());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setEducationLevel(request.getEducationLevel());
        user.setCourseSection(request.getCourseSection());
        user.setInstitution(request.getInstitution());
        user.setAddress(request.getAddress());
        user.setProfilePhotoUrl(request.getProfilePhotoUrl());
        
        String role = request.getRole() != null ? request.getRole() : "ROLE_STUDENT";
        user.setRole(role);
        
        user.setPermissionStatus("PENDING"); // Default status

        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BaseException("Invalid email", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BaseException("Invalid password", HttpStatus.UNAUTHORIZED);
        }

        return TokenResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(user))
                .refreshToken(jwtUtil.generateRefreshToken(user))
                .build();
    }

    @Transactional(readOnly = true)
    public TokenResponse refreshToken(RefreshRequest request) {
        try {
            jwtUtil.validateToken(request.getRefreshToken());
            String email = jwtUtil.getClaims(request.getRefreshToken()).getSubject();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BaseException("User not found", HttpStatus.UNAUTHORIZED));

            return TokenResponse.builder()
                    .accessToken(jwtUtil.generateAccessToken(user))
                    .refreshToken(jwtUtil.generateRefreshToken(user))
                    .build();
        } catch (Exception ex) {
            throw new BaseException("Invalid refresh token", HttpStatus.UNAUTHORIZED);
        }
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse generateStudentToken(Long studentId) {
        User user = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        
        if (!"ROLE_STUDENT".equals(user.getRole())) {
            throw new BaseException("Admin Can only generate token for students", HttpStatus.BAD_REQUEST);
        }

        return TokenResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(user))
                .refreshToken(jwtUtil.generateRefreshToken(user))
                .build();
    }
}
