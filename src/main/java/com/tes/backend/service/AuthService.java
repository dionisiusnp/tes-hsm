package com.tes.backend.service;

import com.tes.backend.dto.AuthResponse;
import com.tes.backend.dto.LoginRequest;
import com.tes.backend.dto.RegisterRequest;
import com.tes.backend.dto.UserResponse;
import com.tes.backend.entity.User;
import com.tes.backend.enums.Role;
import com.tes.backend.exception.BadRequestException;
import com.tes.backend.repository.UserRepository;
import com.tes.backend.security.JwtService;
import com.tes.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email sudah terdaftar: " + email);
        }

        User user = new User();
        user.setNama(request.getNama().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        UserResponse user = new UserResponse(
                principal.getId(), principal.getNama(), principal.getEmail(), principal.getRole(), null);
        return AuthResponse.of(token, jwtService.getExpirationMs(), user);
    }
}
