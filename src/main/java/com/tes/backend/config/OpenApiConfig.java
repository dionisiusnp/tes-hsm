package com.tes.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;
import java.util.List;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Backend Marketplace API",
                version = "1.0",
                description = """
                        API marketplace: produk, transaksi, dan autentikasi JWT.

                        Cara pakai di Swagger UI:
                        1. POST /api/auth/register untuk membuat akun (role USER), atau login dengan akun SUPERADMIN bawaan.
                        2. POST /api/auth/login untuk mendapatkan token.
                        3. Klik tombol Authorize di kanan atas, tempel token-nya (tanpa prefix 'Bearer').
                        """
        )
       
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Tempel JWT hasil dari POST /api/auth/login"
)
public class OpenApiConfig {

    private static final List<String> URUTAN_TAG = List.of("Auth", "Produk", "Transaksi", "Dummy");

   
    @Bean
    public OpenApiCustomizer urutanTagCustomizer() {
        return openApi -> {
            if (openApi.getTags() == null) {
                return;
            }
            openApi.getTags().sort(Comparator.comparingInt(tag -> {
                int posisi = URUTAN_TAG.indexOf(tag.getName());
                return posisi < 0 ? Integer.MAX_VALUE : posisi;
            }));
        };
    }
}
