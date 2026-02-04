package com.portfolio.taskmanagerapi.mapper;

import com.portfolio.taskmanagerapi.dto.request.CreateProjectRequest;
import com.portfolio.taskmanagerapi.dto.response.ProjectDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.ProjectResponse;
import com.portfolio.taskmanagerapi.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface ProjectMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    Project toEntity(CreateProjectRequest request);

    @Mapping(target = "memberCount", expression = "java(project.getMembers().size())")
    @Mapping(target = "taskCount", expression = "java(project.getTasks().size())")
    ProjectResponse toResponse(Project project);

    @Mapping(target = "members", ignore = true)
    @Mapping(target = "taskCount", expression = "java(project.getTasks().size())")
    ProjectDetailResponse toDetailResponse(Project project);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    void updateEntity(CreateProjectRequest request, @MappingTarget Project project);
}
