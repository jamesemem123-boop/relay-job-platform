package com.group.relay.userservice;

import jakarta.validation.constraints.*;

public class Dtos {
    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank String fullName,
            @NotNull Role role) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record ProfileRequest(
            @NotBlank String fullName,
            String phone,
            String location,
            String headline,
            String skills,
            String companyName) {
    }

    public record UserResponse(Long id, String email, Role role, String fullName, String phone,
                               String location, String headline, String skills, String companyName) {
        static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.getFullName(), u.getPhone(),
                    u.getLocation(), u.getHeadline(), u.getSkills(), u.getCompanyName());
        }
    }

    public record LoginResponse(String token, UserResponse user) {
    }
}
