package com.portfolio.taskmanagerapi.service;

import com.portfolio.taskmanagerapi.dto.response.RoleResponse;
import com.portfolio.taskmanagerapi.entity.Role;

import java.util.List;
import java.util.Set;

public interface RoleService {
    List<RoleResponse> getAllRoles();

    Role findByName(String name);

    Set<Role> findByNames(Set<String> names);

    void initializeDefaultRoles();
}
