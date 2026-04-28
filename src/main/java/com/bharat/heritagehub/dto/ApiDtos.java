package com.bharat.heritagehub.dto;

import com.bharat.heritagehub.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class ApiDtos {

    public record RegisterRequest(
            String name,
            @Email @NotBlank String email,
            @NotBlank String password,
            String role
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank String role
    ) {}

    public record AuthResponse(String token, UserResponse user) {}

    public record UserResponse(Long id, String name, String role, String email) {
        public static UserResponse of(Long id, String name, Role role, String email) {
            return new UserResponse(id, name, role.toFrontendValue(), email);
        }
    }

    public record ChangePasswordRequest(@NotBlank String newPassword) {}

    public record ArticleRequest(@NotBlank String title, @NotBlank String content) {}

    public record DiscussionRequest(@NotBlank String topic, @NotBlank String content) {}
}
