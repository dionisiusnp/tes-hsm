package com.tes.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "email wajib diisi")
    private String email;

    @NotBlank(message = "password wajib diisi")
    private String password;
}
