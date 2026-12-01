package com.example.library.security;

import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityInitializer {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        createUserIfMissing("user@test.com", "user123", Role.USER);
        createUserIfMissing("admin@test.com", "admin123", Role.ADMIN);
        System.out.println("Тестовые пользователи готовы: user@test.com и admin@test.com");
    }

    private void createUserIfMissing(String email, String rawPassword, Role role) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(new AppUser(email, passwordEncoder.encode(rawPassword), role));
        }
    }
}
