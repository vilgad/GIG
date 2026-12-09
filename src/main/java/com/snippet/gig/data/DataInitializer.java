package com.snippet.gig.data;

import com.snippet.gig.entity.Role;
import com.snippet.gig.entity.User;
import com.snippet.gig.repository.RoleRepository;
import com.snippet.gig.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Har start pe safe (idempotent) bootstrap:
 *  1. ADMIN / USER / MANAGER roles ensure karta hai.
 *  2. ADMIN_USERNAME, ADMIN_EMAIL, ADMIN_PASSWORD env set hon to pehla admin bana deta hai.
 * Koi default password code mein nahi hai.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private static final List<String> DEFAULT_ROLES = List.of("ADMIN", "USER", "MANAGER");
    private static final int MIN_ADMIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        ensureRoles();
        ensureAdmin();
    }

    private void ensureRoles() {
        for (String name : DEFAULT_ROLES) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(new Role(name));
                log.info("Created role {}", name);
            }
        }
    }

    private void ensureAdmin() {
        if (adminUsername.isBlank() || adminEmail.isBlank() || adminPassword.isBlank()) {
            return;
        }
        if (adminPassword.length() < MIN_ADMIN_PASSWORD_LENGTH) {
            log.warn("ADMIN_PASSWORD is shorter than {} characters, skipping admin bootstrap", MIN_ADMIN_PASSWORD_LENGTH);
            return;
        }
        if (userRepository.existsByUsername(adminUsername) || userRepository.existsByEmail(adminEmail)) {
            return;
        }
        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        User admin = new User();
        admin.setName(adminUsername);
        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.addRole(adminRole);
        userRepository.save(admin);
        log.info("Bootstrap admin '{}' created", adminUsername);
    }
}
