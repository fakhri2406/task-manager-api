package com.portfolio.taskmanagerapi.mapper;

import com.portfolio.taskmanagerapi.dto.response.RoleResponse;
import com.portfolio.taskmanagerapi.entity.Role;
import org.mapstruct.Mapper;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleResponse toResponse(Role role);

    Set<RoleResponse> toResponseSet(Set<Role> roles);
}
