package com.tes.backend.service;

import com.tes.backend.dto.auth.AuthResponse;
import com.tes.backend.dto.auth.LoginRequest;
import com.tes.backend.dto.auth.RegisterRequest;
import com.tes.backend.enums.Role;
import com.tes.backend.entity.User;
import com.tes.backend.exception.ConflictException;
import com.tes.backend.exception.UnauthorizedException;
import com.tes.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email sudah terdaftar");
        }

        User user = new User();

        user.setNama(request.getNama());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.USER);

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Email atau password salah"
                        )
                );

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new UnauthorizedException(
                    "Email atau password salah"
            );
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }
}