package com.industriatech.gestionale.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.industriatech.gestionale.entity.User;
import com.industriatech.gestionale.repository.UserRepository;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public BootstrapAdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-admin.email:}") String email,
            @Value("${app.security.bootstrap-admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            logger.warn("No bootstrap admin configured; set INDUSTRIATECH_BOOTSTRAP_ADMIN_EMAIL and password to create one");
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Both bootstrap admin email and password must be configured");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            User existing = userRepository.findByEmailIgnoreCase(email).orElseThrow();
            if (existing.getRole() != User.Role.ADMIN) {
                throw new IllegalStateException("Bootstrap admin email already belongs to a non-admin account");
            }
            return;
        }

        User admin = User.create(
                "Bootstrap",
                "Admin",
                email,
                passwordEncoder.encode(password),
                User.Role.ADMIN,
                User.AccountStatus.ACTIVE);
        userRepository.save(admin);
        logger.info("Bootstrap admin account created");
    }
}
