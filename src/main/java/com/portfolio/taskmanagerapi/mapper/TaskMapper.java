package com.portfolio.taskmanagerapi.mapper;

import com.portfolio.taskmanagerapi.dto.request.CreateTaskRequest;
import com.portfolio.taskmanagerapi.dto.response.TaskActivityResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskDetailResponse;
import com.portfolio.taskmanagerapi.dto.response.TaskResponse;
import com.portfolio.taskmanagerapi.entity.Task;
import com.portfolio.taskmanagerapi.entity.TaskActivity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface TaskMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "activities", ignore = true)
    Task toEntity(CreateTaskRequest request);

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(target = "commentCount", expression = "java(task.getComments().size())")
    TaskResponse toResponse(Task task);

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "project.name", target = "projectName")
    @Mapping(target = "recentComments", ignore = true)
    @Mapping(target = "commentCount", expression = "java(task.getComments().size())")
    TaskDetailResponse toDetailResponse(Task task);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "activities", ignore = true)
    void updateEntity(CreateTaskRequest request, @MappingTarget Task task);

    TaskActivityResponse toActivityResponse(TaskActivity activity);
}
