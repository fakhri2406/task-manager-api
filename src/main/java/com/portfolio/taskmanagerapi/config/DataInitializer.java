package com.portfolio.taskmanagerapi.config;

import com.portfolio.taskmanagerapi.entity.Role;
import com.portfolio.taskmanagerapi.entity.User;
import com.portfolio.taskmanagerapi.repository.RoleRepository;
import com.portfolio.taskmanagerapi.repository.UserRepository;
import com.portfolio.taskmanagerapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleService roleService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.first-name}")
    private String adminFirstName;

    @Value("${app.admin.last-name}")
    private String adminLastName;

    @Override
    public void run(String... args) {
        log.info("Initializing application data...");
        roleService.initializeDefaultRoles();
        initializeDefaultAdmin();
        log.info("Application data initialization completed");
    }

    private void initializeDefaultAdmin() {
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Admin user already exists: {}", adminEmail);
            return;
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("Admin role not found"));
        Role managerRole = roleRepository.findByName("MANAGER")
                .orElseThrow(() -> new RuntimeException("Manager role not found"));
        Role memberRole = roleRepository.findByName("MEMBER")
                .orElseThrow(() -> new RuntimeException("Member role not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        roles.add(managerRole);
        roles.add(memberRole);

        User admin = User.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .firstName(adminFirstName)
                .lastName(adminLastName)
                .enabled(true)
                .roles(roles)
                .build();

        userRepository.save(admin);
        log.info("Default admin user created: {}", adminEmail);
    }
}
