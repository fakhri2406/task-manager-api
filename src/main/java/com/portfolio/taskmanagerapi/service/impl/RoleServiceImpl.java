package com.portfolio.taskmanagerapi.service.impl;

import com.portfolio.taskmanagerapi.dto.response.RoleResponse;
import com.portfolio.taskmanagerapi.entity.Role;
import com.portfolio.taskmanagerapi.exception.ResourceNotFoundException;
import com.portfolio.taskmanagerapi.mapper.RoleMapper;
import com.portfolio.taskmanagerapi.repository.RoleRepository;
import com.portfolio.taskmanagerapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", name));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Role> findByNames(Set<String> names) {
        Set<Role> roles = new HashSet<>();
        for (String name : names) {
            roles.add(findByName(name));
        }
        return roles;
    }

    @Override
    @Transactional
    public void initializeDefaultRoles() {
        log.info("Initializing default roles");

        createRoleIfNotExists("ADMIN", "Administrator with full access");
        createRoleIfNotExists("MANAGER", "Project manager with elevated privileges");
        createRoleIfNotExists("MEMBER", "Regular team member");

        log.info("Default roles initialized");
    }

    private void createRoleIfNotExists(String name, String description) {
        if (!roleRepository.existsByName(name)) {
            Role role = Role.builder()
                    .name(name)
                    .description(description)
                    .build();
            roleRepository.save(role);
            log.info("Created role: {}", name);
        }
    }
}
