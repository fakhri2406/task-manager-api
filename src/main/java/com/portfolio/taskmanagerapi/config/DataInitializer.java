package com.portfolio.taskmanagerapi.config;

import com.portfolio.taskmanagerapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleService roleService;

    @Override
    public void run(String... args) {
        log.info("Initializing application data...");
        roleService.initializeDefaultRoles();
        log.info("Application data initialization completed");
    }
}
