package com.alphabitagama.authservice.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    private String password;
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
    private String role; // Optional, defaults to ROLE_STUDENT
}
