package com.tes.backend.config;

import com.tes.backend.entity.User;
import com.tes.backend.enums.Role;
import com.tes.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Component
@ConditionalOnProperty(name = "app.seed.superadmin.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class SuperadminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.superadmin.nama}")
    private String nama;

    @Value("${app.seed.superadmin.email}")
    private String email;

    @Value("${app.seed.superadmin.password}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            log.info("Akun SUPERADMIN '{}' sudah ada, seeding dilewati.", normalizedEmail);
            return;
        }

        User admin = new User();
        admin.setNama(nama);
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.SUPERADMIN);
        userRepository.save(admin);

        log.warn("Akun SUPERADMIN dibuat: {} — ganti passwordnya lewat env SUPERADMIN_PASSWORD sebelum dipakai serius.",
                normalizedEmail);
    }
}
