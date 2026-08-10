package com.alphabitagama.authservice.dto;

import com.alphabitagama.authservice.entity.User;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String guardianName;
    private String guardianPhone;
    private String gender;
    private String dateOfBirth;
    private String educationLevel;
    private String courseSection;
    private String institution;
    private String address;
    private String profilePhotoUrl;
    private String role;
    private String permissionStatus;
    private LocalDateTime createdAt;

    public static UserResponse fromEntity(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhone(user.getPhone());
        dto.setGuardianName(user.getGuardianName());
        dto.setGuardianPhone(user.getGuardianPhone());
        dto.setGender(user.getGender());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setEducationLevel(user.getEducationLevel());
        dto.setCourseSection(user.getCourseSection());
        dto.setInstitution(user.getInstitution());
        dto.setAddress(user.getAddress());
        dto.setProfilePhotoUrl(user.getProfilePhotoUrl());
        dto.setRole(user.getRole());
        dto.setPermissionStatus(user.getPermissionStatus());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
