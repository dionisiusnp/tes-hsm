package com.tes.backend.dto;

import com.tes.backend.entity.User;
import com.tes.backend.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String nama,
        String email,
        Role role,
        LocalDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getNama(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
