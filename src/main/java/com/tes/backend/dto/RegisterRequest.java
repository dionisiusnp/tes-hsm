package com.tes.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "nama wajib diisi")
    @Size(max = 100, message = "nama maksimal 100 karakter")
    private String nama;

    @NotBlank(message = "email wajib diisi")
    @Email(message = "format email tidak valid")
    @Size(max = 190, message = "email maksimal 190 karakter")
    private String email;

    @NotBlank(message = "password wajib diisi")
    @Size(min = 6, max = 72, message = "password minimal 6 karakter")
    private String password;
}
